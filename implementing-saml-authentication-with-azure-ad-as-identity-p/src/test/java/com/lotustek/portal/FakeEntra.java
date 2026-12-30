package com.lotustek.portal;

import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.math.BigInteger;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;

import javax.xml.crypto.dsig.CanonicalizationMethod;
import javax.xml.crypto.dsig.DigestMethod;
import javax.xml.crypto.dsig.SignatureMethod;
import javax.xml.crypto.dsig.Transform;
import javax.xml.crypto.dsig.XMLSignatureFactory;
import javax.xml.crypto.dsig.dom.DOMSignContext;
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;
import javax.xml.crypto.dsig.spec.TransformParameterSpec;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.springframework.web.util.UriComponentsBuilder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

/** A stand-in for Entra ID: same issuer format and claim names, but it signs with its own throwaway key. */
class FakeEntra {

    static final String TENANT = "00000000-1111-2222-3333-444444444444";
    static final String ISSUER = "https://sts.windows.net/" + TENANT + "/";
    static final String LOGIN_URL = "https://login.microsoftonline.com/" + TENANT + "/saml2";
    static final String ACS = "http://localhost/login/saml2/sso/entra";
    static final String AUDIENCE = "urn:lotustek:portal";

    private final KeyPair keys;
    private final X509Certificate certificate;

    FakeEntra() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            this.keys = generator.generateKeyPair();
            X500Name name = new X500Name("CN=Fake Entra");
            Instant now = Instant.now();
            var builder = new JcaX509v3CertificateBuilder(name, BigInteger.ONE,
                Date.from(now.minus(1, ChronoUnit.DAYS)), Date.from(now.plus(1, ChronoUnit.DAYS)),
                name, keys.getPublic());
            this.certificate = new JcaX509CertificateConverter().getCertificate(
                builder.build(new JcaContentSignerBuilder("SHA256withRSA").build(keys.getPrivate())));
        }
        catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    String metadata() throws Exception {
        return """
            <EntityDescriptor entityID="%s" xmlns="urn:oasis:names:tc:SAML:2.0:metadata">
              <IDPSSODescriptor protocolSupportEnumeration="urn:oasis:names:tc:SAML:2.0:protocol">
                <KeyDescriptor use="signing">
                  <KeyInfo xmlns="http://www.w3.org/2000/09/xmldsig#">
                    <X509Data><X509Certificate>%s</X509Certificate></X509Data>
                  </KeyInfo>
                </KeyDescriptor>
                <SingleSignOnService Binding="urn:oasis:names:tc:SAML:2.0:bindings:HTTP-Redirect" Location="%s"/>
              </IDPSSODescriptor>
            </EntityDescriptor>
            """.formatted(ISSUER, Base64.getEncoder().encodeToString(certificate.getEncoded()), LOGIN_URL);
    }

    /** Reads the AuthnRequest XML out of the redirect URL that Spring Security sends the browser to. */
    static String authnRequest(String redirectUrl) throws Exception {
        String encoded = UriComponentsBuilder.fromUri(URI.create(redirectUrl)).build()
            .getQueryParams().getFirst("SAMLRequest");
        byte[] deflated = Base64.getMimeDecoder().decode(
            java.net.URLDecoder.decode(encoded, StandardCharsets.UTF_8));
        try (var in = new InflaterInputStream(new ByteArrayInputStream(deflated), new Inflater(true))) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    static String attribute(String xml, String name) {
        var matcher = Pattern.compile("\\b" + name + "=\"([^\"]+)\"").matcher(xml);
        if (!matcher.find()) {
            throw new IllegalArgumentException(name + " not found in " + xml);
        }
        return matcher.group(1);
    }

    /** A Base64 SAMLResponse whose assertion is signed, as Entra does by default. */
    String response(String requestId, Map<String, List<String>> claims) throws Exception {
        Instant now = Instant.now();
        StringBuilder attributes = new StringBuilder();
        claims.forEach((name, values) -> {
            attributes.append("<Attribute Name=\"").append(name).append("\">");
            values.forEach(value -> attributes.append("<AttributeValue>").append(value).append("</AttributeValue>"));
            attributes.append("</Attribute>");
        });
        String xml = """
            <samlp:Response xmlns:samlp="urn:oasis:names:tc:SAML:2.0:protocol" ID="_%1$s" Version="2.0" \
            IssueInstant="%2$s" Destination="%3$s" InResponseTo="%4$s">\
            <Issuer xmlns="urn:oasis:names:tc:SAML:2.0:assertion">%5$s</Issuer>\
            <samlp:Status><samlp:StatusCode Value="urn:oasis:names:tc:SAML:2.0:status:Success"/></samlp:Status>\
            <Assertion xmlns="urn:oasis:names:tc:SAML:2.0:assertion" ID="_%6$s" IssueInstant="%2$s" Version="2.0">\
            <Issuer>%5$s</Issuer>\
            <Subject><NameID Format="urn:oasis:names:tc:SAML:1.1:nameid-format:emailAddress">mai@example.com</NameID>\
            <SubjectConfirmation Method="urn:oasis:names:tc:SAML:2.0:cm:bearer">\
            <SubjectConfirmationData InResponseTo="%4$s" NotOnOrAfter="%7$s" Recipient="%3$s"/>\
            </SubjectConfirmation></Subject>\
            <Conditions NotBefore="%8$s" NotOnOrAfter="%7$s">\
            <AudienceRestriction><Audience>%9$s</Audience></AudienceRestriction></Conditions>\
            <AttributeStatement>%10$s</AttributeStatement>\
            <AuthnStatement AuthnInstant="%2$s" SessionIndex="_session"><AuthnContext>\
            <AuthnContextClassRef>urn:oasis:names:tc:SAML:2.0:ac:classes:Password</AuthnContextClassRef>\
            </AuthnContext></AuthnStatement></Assertion></samlp:Response>"""
            .formatted(UUID.randomUUID(), now, ACS, requestId, ISSUER, UUID.randomUUID(),
                now.plus(70, ChronoUnit.MINUTES), now.minus(5, ChronoUnit.MINUTES), AUDIENCE, attributes);
        return Base64.getEncoder().encodeToString(sign(xml).getBytes(StandardCharsets.UTF_8));
    }

    private String sign(String xml) throws Exception {
        var factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        Document document = factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
        Element assertion = (Element) document
            .getElementsByTagNameNS("urn:oasis:names:tc:SAML:2.0:assertion", "Assertion").item(0);
        assertion.setIdAttribute("ID", true);

        XMLSignatureFactory signatures = XMLSignatureFactory.getInstance("DOM");
        var reference = signatures.newReference("#" + assertion.getAttribute("ID"),
            signatures.newDigestMethod(DigestMethod.SHA256, null),
            List.of(signatures.newTransform(Transform.ENVELOPED, (TransformParameterSpec) null),
                signatures.newTransform(CanonicalizationMethod.EXCLUSIVE, (TransformParameterSpec) null)),
            null, null);
        var signedInfo = signatures.newSignedInfo(
            signatures.newCanonicalizationMethod(CanonicalizationMethod.EXCLUSIVE, (C14NMethodParameterSpec) null),
            signatures.newSignatureMethod(SignatureMethod.RSA_SHA256, null), List.of(reference));
        var context = new DOMSignContext(keys.getPrivate(), assertion, assertion.getFirstChild().getNextSibling());
        signatures.newXMLSignature(signedInfo, null).sign(context);

        var transformer = TransformerFactory.newInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
        var out = new StringWriter();
        transformer.transform(new DOMSource(document), new StreamResult(out));
        return out.toString();
    }
}
