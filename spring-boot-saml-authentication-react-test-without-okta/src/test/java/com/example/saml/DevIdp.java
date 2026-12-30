package com.example.saml;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.math.BigInteger;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;

import javax.xml.crypto.dsig.CanonicalizationMethod;
import javax.xml.crypto.dsig.DigestMethod;
import javax.xml.crypto.dsig.Reference;
import javax.xml.crypto.dsig.SignatureMethod;
import javax.xml.crypto.dsig.SignedInfo;
import javax.xml.crypto.dsig.Transform;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMSignContext;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

/**
 * A tiny SAML identity provider for development and tests. It has no passwords, so it lives in
 * src/test and never ends up in the production jar.
 */
final class DevIdp implements AutoCloseable {

    record User(String email, String displayName, List<String> groups) {
    }

    /** What the app asked for in its AuthnRequest. */
    record LoginRequest(String id, String acsUrl, String spEntityId) {
    }

    static final User ANA = new User("ana@example.com", "Ana Ruiz", List.of("hr-payroll", "book-club"));
    static final User BEN = new User("ben@example.com", "Ben Okoro", List.of("engineering"));

    private static final String DSIG = "http://www.w3.org/2000/09/xmldsig#";

    private final HttpServer server;
    private final KeyPair keys;
    private final X509Certificate certificate;

    private DevIdp(int port) throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        this.keys = generator.generateKeyPair();
        this.certificate = selfSigned(this.keys);
        this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        this.server.createContext("/metadata", exchange -> send(exchange, "application/xml", metadata()));
        this.server.createContext("/sso", exchange -> send(exchange, "text/html", loginPage(exchange)));
        this.server.start();
    }

    /** Port 0 picks a free port. */
    static DevIdp start(int port) {
        try {
            return new DevIdp(port);
        }
        catch (Exception ex) {
            throw new IllegalStateException("Could not start the dev IdP", ex);
        }
    }

    String url() {
        return "http://127.0.0.1:" + this.server.getAddress().getPort();
    }

    String metadataUri() {
        return url() + "/metadata";
    }

    @Override
    public void close() {
        this.server.stop(0);
    }

    static LoginRequest read(String samlRequest) {
        try (InflaterInputStream xml = new InflaterInputStream(
                new ByteArrayInputStream(Base64.getMimeDecoder().decode(samlRequest)), new Inflater(true))) {
            Element request = parse(new String(xml.readAllBytes(), StandardCharsets.UTF_8)).getDocumentElement();
            String issuer = request.getElementsByTagNameNS("*", "Issuer").item(0).getTextContent();
            return new LoginRequest(request.getAttribute("ID"),
                    request.getAttribute("AssertionConsumerServiceURL"), issuer);
        }
        catch (Exception ex) {
            throw new IllegalArgumentException("Not a valid SAMLRequest", ex);
        }
    }

    /** A signed response, Base64 encoded like the SAMLResponse form field. */
    String respond(LoginRequest request, User user) {
        return respond(request, user, Instant.now());
    }

    String respond(LoginRequest request, User user, Instant issuedAt) {
        Instant now = issuedAt.truncatedTo(ChronoUnit.SECONDS);
        Instant expires = now.plus(Duration.ofMinutes(5));
        String groups = user.groups().stream()
            .map(group -> "<saml:AttributeValue>" + group + "</saml:AttributeValue>")
            .collect(Collectors.joining());
        String xml = """
                <samlp:Response xmlns:samlp="urn:oasis:names:tc:SAML:2.0:protocol" \
                xmlns:saml="urn:oasis:names:tc:SAML:2.0:assertion" ID="_%1$s" Version="2.0" \
                IssueInstant="%3$s" Destination="%5$s" InResponseTo="%6$s">\
                <saml:Issuer>%7$s</saml:Issuer>\
                <samlp:Status><samlp:StatusCode Value="urn:oasis:names:tc:SAML:2.0:status:Success"/></samlp:Status>\
                <saml:Assertion ID="_%2$s" Version="2.0" IssueInstant="%3$s">\
                <saml:Issuer>%7$s</saml:Issuer>\
                <saml:Subject><saml:NameID>%8$s</saml:NameID>\
                <saml:SubjectConfirmation Method="urn:oasis:names:tc:SAML:2.0:cm:bearer">\
                <saml:SubjectConfirmationData NotOnOrAfter="%4$s" Recipient="%5$s" InResponseTo="%6$s"/>\
                </saml:SubjectConfirmation></saml:Subject>\
                <saml:Conditions NotBefore="%3$s" NotOnOrAfter="%4$s">\
                <saml:AudienceRestriction><saml:Audience>%9$s</saml:Audience></saml:AudienceRestriction>\
                </saml:Conditions>\
                <saml:AuthnStatement AuthnInstant="%3$s"><saml:AuthnContext><saml:AuthnContextClassRef>\
                urn:oasis:names:tc:SAML:2.0:ac:classes:Password\
                </saml:AuthnContextClassRef></saml:AuthnContext></saml:AuthnStatement>\
                <saml:AttributeStatement>\
                <saml:Attribute Name="displayName"><saml:AttributeValue>%10$s</saml:AttributeValue></saml:Attribute>\
                <saml:Attribute Name="groups">%11$s</saml:Attribute>\
                </saml:AttributeStatement></saml:Assertion></samlp:Response>"""
            .formatted(UUID.randomUUID(), UUID.randomUUID(), now, expires, request.acsUrl(), request.id(),
                    url(), user.email(), request.spEntityId(), user.displayName(), groups);
        try {
            return Base64.getEncoder().encodeToString(signAssertion(xml).getBytes(StandardCharsets.UTF_8));
        }
        catch (Exception ex) {
            throw new IllegalStateException("Could not sign the assertion", ex);
        }
    }

    private String signAssertion(String xml) throws Exception {
        Document document = parse(xml);
        Element assertion = (Element) document.getElementsByTagNameNS("*", "Assertion").item(0);
        assertion.setIdAttribute("ID", true);

        XMLSignatureFactory factory = XMLSignatureFactory.getInstance("DOM");
        Reference reference = factory.newReference("#" + assertion.getAttribute("ID"),
                factory.newDigestMethod(DigestMethod.SHA256, null),
                List.of(factory.newTransform(Transform.ENVELOPED, (TransformParameterSpec) null),
                        factory.newTransform(CanonicalizationMethod.EXCLUSIVE, (TransformParameterSpec) null)),
                null, null);
        SignedInfo signedInfo = factory.newSignedInfo(
                factory.newCanonicalizationMethod(CanonicalizationMethod.EXCLUSIVE, (C14NMethodParameterSpec) null),
                factory.newSignatureMethod(SignatureMethod.RSA_SHA256, null), List.of(reference));

        // The SAML schema wants the signature right after the Issuer
        DOMSignContext context = new DOMSignContext(this.keys.getPrivate(), assertion,
                assertion.getElementsByTagNameNS("*", "Subject").item(0));
        context.setDefaultNamespacePrefix("ds");
        factory.newXMLSignature(signedInfo, null).sign(context);

        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
        StringWriter out = new StringWriter();
        transformer.transform(new DOMSource(document), new StreamResult(out));
        return out.toString();
    }

    private String metadata() {
        try {
            return """
                    <md:EntityDescriptor xmlns:md="urn:oasis:names:tc:SAML:2.0:metadata" entityID="%1$s">
                      <md:IDPSSODescriptor protocolSupportEnumeration="urn:oasis:names:tc:SAML:2.0:protocol">
                        <md:KeyDescriptor use="signing">
                          <ds:KeyInfo xmlns:ds="%2$s"><ds:X509Data>
                            <ds:X509Certificate>%3$s</ds:X509Certificate>
                          </ds:X509Data></ds:KeyInfo>
                        </md:KeyDescriptor>
                        <md:SingleSignOnService Location="%1$s/sso"
                            Binding="urn:oasis:names:tc:SAML:2.0:bindings:HTTP-Redirect"/>
                      </md:IDPSSODescriptor>
                    </md:EntityDescriptor>
                    """.formatted(url(), DSIG, Base64.getEncoder().encodeToString(this.certificate.getEncoded()));
        }
        catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    private String loginPage(HttpExchange exchange) {
        Map<String, String> query = Arrays.stream(exchange.getRequestURI().getRawQuery().split("&"))
            .map(pair -> pair.split("=", 2))
            .collect(Collectors.toMap(pair -> pair[0],
                    pair -> URLDecoder.decode(pair[1], StandardCharsets.UTF_8)));
        LoginRequest request = read(query.get("SAMLRequest"));
        String relayState = query.getOrDefault("RelayState", "").replaceAll("[^A-Za-z0-9-]", "");
        String forms = List.of(ANA, BEN).stream().map(user -> """
                <form method="post" action="%s">
                  <input type="hidden" name="SAMLResponse" value="%s">
                  <input type="hidden" name="RelayState" value="%s">
                  <button>Sign in as %s %s</button>
                </form>
                """.formatted(request.acsUrl().replace("\"", "&quot;"), respond(request, user), relayState,
                    user.displayName(), user.groups())).collect(Collectors.joining());
        return "<!doctype html><title>Dev IdP</title><h1>Dev IdP: no password, local use only</h1>" + forms;
    }

    private static void send(HttpExchange exchange, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", type + ";charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (exchange) {
            exchange.getResponseBody().write(bytes);
        }
    }

    private static Document parse(String xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        return factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
    }

    private static X509Certificate selfSigned(KeyPair keys) throws Exception {
        X500Name name = new X500Name("CN=dev-idp");
        Instant now = Instant.now();
        return new JcaX509CertificateConverter().getCertificate(
                new JcaX509v3CertificateBuilder(name, BigInteger.valueOf(now.toEpochMilli()),
                        Date.from(now.minus(Duration.ofDays(1))), Date.from(now.plus(Duration.ofDays(30))),
                        name, keys.getPublic())
                    .build(new JcaContentSignerBuilder("SHA256withRSA").build(keys.getPrivate())));
    }
}
