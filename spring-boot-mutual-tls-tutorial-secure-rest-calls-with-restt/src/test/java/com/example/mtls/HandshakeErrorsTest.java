package com.example.mtls;

import java.nio.file.Path;

import io.netty.pkitesting.X509Bundle;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.pem.PemSslStoreBundle;
import org.springframework.boot.ssl.pem.PemSslStoreDetails;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Breaks the setup in one way per test and checks which error the client sees. */
@SuppressWarnings("removal")
class HandshakeErrorsTest {

    @TempDir
    static Path dir;

    static X509Bundle ca;
    static ConfigurableApplicationContext partner;

    @BeforeAll
    static void startPartner() throws Exception {
        ca = TestPki.newCa("Test CA");
        TestPki.write(dir, "ca", ca);
        TestPki.write(dir, "server", TestPki.newServerCertificate(ca));
        partner = TestPki.startPartner(dir);
    }

    @AfterAll
    static void stopPartner() {
        partner.close();
    }

    @Test
    void goodCertificateIsAccepted() throws Exception {
        PemSslStoreDetails keystore = keystore(TestPki.newClientCertificate(ca, "orders-service"));

        assertThat(call(keystore, truststore(), "localhost")).isEqualTo("Hello, CN=orders-service");
    }

    @Test
    void noClientCertificate() {
        assertThatThrownBy(() -> call(null, truststore(), "localhost"))
                .hasStackTraceContaining("Received fatal alert: bad_certificate");
    }

    @Test
    void certificateWithoutPrivateKeyIsNeverSent() throws Exception {
        X509Bundle client = TestPki.newClientCertificate(ca, "orders-service");
        PemSslStoreDetails noKey = PemSslStoreDetails.forCertificate(client.getCertificatePEM());

        assertThatThrownBy(() -> call(noKey, truststore(), "localhost"))
                .hasStackTraceContaining("Received fatal alert: bad_certificate");
    }

    @Test
    void certificateFromAnotherCaIsNeverSent() throws Exception {
        X509Bundle otherCa = TestPki.newCa("Other CA");
        PemSslStoreDetails keystore = keystore(TestPki.newClientCertificate(otherCa, "orders-service"));

        assertThatThrownBy(() -> call(keystore, truststore(), "localhost"))
                .hasStackTraceContaining("Received fatal alert: bad_certificate");
    }

    @Test
    void expiredCertificateIsSentAndRejected() throws Exception {
        PemSslStoreDetails keystore = keystore(TestPki.newExpiredClientCertificate(ca, "orders-service"));

        assertThatThrownBy(() -> call(keystore, truststore(), "localhost"))
                .hasStackTraceContaining("Received fatal alert: certificate_unknown");
    }

    @Test
    void serverCertificateReusedAsClientCertificateIsRejected() throws Exception {
        PemSslStoreDetails keystore = keystore(TestPki.newServerCertificate(ca));

        assertThatThrownBy(() -> call(keystore, truststore(), "localhost"))
                .hasStackTraceContaining("Received fatal alert: certificate_unknown");
    }

    @Test
    void missingTruststoreFailsOnTheClientSide() throws Exception {
        PemSslStoreDetails keystore = keystore(TestPki.newClientCertificate(ca, "orders-service"));

        assertThatThrownBy(() -> call(keystore, null, "localhost"))
                .hasStackTraceContaining("PKIX path building failed");
    }

    @Test
    void wrongHostNameFailsOnTheClientSide() throws Exception {
        PemSslStoreDetails keystore = keystore(TestPki.newClientCertificate(ca, "orders-service"));

        assertThatThrownBy(() -> call(keystore, truststore(), "127.0.0.1"))
                .hasStackTraceContaining("No subject alternative names matching IP address 127.0.0.1 found");
    }

    private static PemSslStoreDetails keystore(X509Bundle client) {
        return PemSslStoreDetails.forCertificate(client.getCertificatePEM())
                .withPrivateKey(client.getPrivateKeyPEM());
    }

    private static PemSslStoreDetails truststore() {
        return PemSslStoreDetails.forCertificate(ca.getCertificatePEM());
    }

    private static String call(PemSslStoreDetails keystore, PemSslStoreDetails truststore, String host) {
        SslBundle bundle = SslBundle.of(new PemSslStoreBundle(keystore, truststore));
        RestTemplate restTemplate = new RestTemplate(
                ClientHttpRequestFactoryBuilder.jdk().build(HttpClientSettings.ofSslBundle(bundle)));
        String url = "https://" + host + ":" + TestPki.port(partner) + "/secure-endpoint";
        return restTemplate.getForObject(url, String.class);
    }
}
