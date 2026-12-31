package com.example.mtls;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import com.example.partner.PartnerApplication;
import io.netty.pkitesting.CertificateBuilder;
import io.netty.pkitesting.CertificateBuilder.ExtendedKeyUsage;
import io.netty.pkitesting.X509Bundle;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.context.DynamicPropertyRegistry;

/** Creates certificates for the tests and starts the partner API with them. */
final class TestPki {

    private TestPki() {
    }

    static X509Bundle newCa(String name) throws Exception {
        return new CertificateBuilder()
                .subject("CN=" + name)
                .setIsCertificateAuthority(true)
                .buildSelfSigned();
    }

    static X509Bundle newServerCertificate(X509Bundle ca) throws Exception {
        return new CertificateBuilder()
                .subject("CN=localhost")
                .addSanDnsName("localhost")
                .addExtendedKeyUsage(ExtendedKeyUsage.PKIX_KP_SERVER_AUTH)
                .buildIssuedBy(ca);
    }

    static X509Bundle newClientCertificate(X509Bundle ca, String name) throws Exception {
        return new CertificateBuilder()
                .subject("CN=" + name)
                .addExtendedKeyUsage(ExtendedKeyUsage.PKIX_KP_CLIENT_AUTH)
                .buildIssuedBy(ca);
    }

    static X509Bundle newExpiredClientCertificate(X509Bundle ca, String name) throws Exception {
        return new CertificateBuilder()
                .subject("CN=" + name)
                .notBefore(Instant.now().minus(2, ChronoUnit.HOURS))
                .notAfter(Instant.now().minus(1, ChronoUnit.HOURS))
                .addExtendedKeyUsage(ExtendedKeyUsage.PKIX_KP_CLIENT_AUTH)
                .buildIssuedBy(ca);
    }

    static void write(Path dir, String name, X509Bundle bundle) throws IOException {
        Files.writeString(dir.resolve(name + ".crt"), bundle.getCertificatePEM());
        Files.writeString(dir.resolve(name + ".key"), bundle.getPrivateKeyPEM());
    }

    /** Starts the partner API on a random port. The folder needs server.crt, server.key and ca.crt. */
    static ConfigurableApplicationContext startPartner(Path dir) {
        String bundle = "--spring.ssl.bundle.pem.server.";
        return PartnerApplication.builder().run(
                "--server.port=0",
                bundle + "keystore.certificate=file:" + dir.resolve("server.crt"),
                bundle + "keystore.private-key=file:" + dir.resolve("server.key"),
                bundle + "truststore.certificate=file:" + dir.resolve("ca.crt"));
    }

    /** Points the client app at the test certificates and the running partner API. */
    static void useCertificates(DynamicPropertyRegistry registry, Path dir,
            ConfigurableApplicationContext partner) {
        String bundle = "spring.ssl.bundle.pem.partner.";
        registry.add(bundle + "keystore.certificate", () -> "file:" + dir.resolve("client.crt"));
        registry.add(bundle + "keystore.private-key", () -> "file:" + dir.resolve("client.key"));
        registry.add(bundle + "truststore.certificate", () -> "file:" + dir.resolve("ca.crt"));
        registry.add("external.secure-api-url",
                () -> "https://localhost:" + port(partner) + "/secure-endpoint");
    }

    static int port(ConfigurableApplicationContext partner) {
        return ((WebServerApplicationContext) partner).getWebServer().getPort();
    }
}
