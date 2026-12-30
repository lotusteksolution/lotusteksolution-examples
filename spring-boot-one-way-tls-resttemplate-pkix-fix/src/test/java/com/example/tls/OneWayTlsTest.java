package com.example.tls;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.util.Arrays;

import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

import com.sun.net.httpserver.HttpsServer;
import io.netty.pkitesting.X509Bundle;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.ssl.SslAutoConfiguration;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.boot.ssl.SslBundle;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.boot.ssl.SslStoreBundle;
import org.springframework.boot.ssl.pem.PemSslStoreBundle;
import org.springframework.boot.ssl.pem.PemSslStoreDetails;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@SuppressWarnings("removal")
class OneWayTlsTest {

    @TempDir
    static Path tempDir;

    static X509Bundle ca;
    static X509Bundle serverCertificate;
    static HttpsServer server;

    @Autowired
    PartnerClient partnerClient;

    @Autowired
    RestTemplate partnerRestTemplate;

    @Autowired
    RestClient partnerRestClient;

    @Autowired
    SslBundles sslBundles;

    @DynamicPropertySource
    static void partnerProperties(DynamicPropertyRegistry registry) throws Exception {
        ca = TestPki.newCa("Partner Test CA");
        serverCertificate = TestPki.newServerCertificate(ca, "localhost");
        server = TestPki.startServer(serverCertificate);

        Path caFile = Files.writeString(tempDir.resolve("partner-ca.pem"), ca.getCertificatePEM());
        registry.add("spring.ssl.bundle.pem.partner.truststore.certificate", () -> "file:" + caFile);
        registry.add("partner.base-url", () -> "https://localhost:" + server.getAddress().getPort());
    }

    @AfterAll
    static void stopServer() {
        server.stop(0);
    }

    @Test
    void plainRestTemplateFailsWithPkixError() throws Exception {
        String url = TestPki.url(server) + "/status";

        assertThatThrownBy(() -> new RestTemplate().getForObject(url, String.class))
                .hasStackTraceContaining("PKIX path building failed");
    }

    @Test
    void restTemplateWithBundleTrustsThePartner() {
        assertThat(partnerClient.getStatus()).isEqualTo("partner is up");
    }

    @Test
    void restClientReusesTheSameTlsSetup() throws Exception {
        String body = partnerRestClient.get()
                .uri(TestPki.url(server) + "/status")
                .retrieve()
                .body(String.class);

        assertThat(body).isEqualTo("partner is up");
    }

    @Test
    void trustingTheCaSurvivesCertificateRenewal() throws Exception {
        HttpsServer renewed = TestPki.startServer(TestPki.newServerCertificate(ca, "localhost"));
        try {
            assertThat(partnerRestTemplate.getForObject(TestPki.url(renewed) + "/status", String.class))
                    .isEqualTo("partner is up");
        }
        finally {
            renewed.stop(0);
        }
    }

    @Test
    void trustingOnlyTheServerCertificateBreaksOnRenewal() throws Exception {
        RestTemplate pinned = restTemplateTrusting(serverCertificate.getCertificatePEM());
        assertThat(pinned.getForObject(TestPki.url(server) + "/status", String.class))
                .isEqualTo("partner is up");

        HttpsServer renewed = TestPki.startServer(TestPki.newServerCertificate(ca, "localhost"));
        try {
            String url = TestPki.url(renewed) + "/status";
            assertThatThrownBy(() -> pinned.getForObject(url, String.class))
                    .hasStackTraceContaining("PKIX path");
        }
        finally {
            renewed.stop(0);
        }
    }

    @Test
    void onePemFileCanHoldTheOldAndTheNewCa() throws Exception {
        X509Bundle newCa = TestPki.newCa("Partner Test CA 2");
        RestTemplate trustsBoth = restTemplateTrusting(
                ca.getCertificatePEM() + "\n" + newCa.getCertificatePEM());

        HttpsServer switched = TestPki.startServer(TestPki.newServerCertificate(newCa, "localhost"));
        try {
            assertThat(trustsBoth.getForObject(TestPki.url(server) + "/status", String.class))
                    .isEqualTo("partner is up");
            assertThat(trustsBoth.getForObject(TestPki.url(switched) + "/status", String.class))
                    .isEqualTo("partner is up");
        }
        finally {
            switched.stop(0);
        }
    }

    @Test
    void trustedCertificateForAnotherHostIsStillRejected() throws Exception {
        HttpsServer wrongHost = TestPki.startServer(TestPki.newServerCertificate(ca, "other.example.com"));
        try {
            String url = TestPki.url(wrongHost) + "/status";
            assertThatThrownBy(() -> partnerRestTemplate.getForObject(url, String.class))
                    .hasStackTraceContaining("No subject alternative DNS name matching localhost found");
        }
        finally {
            wrongHost.stop(0);
        }
    }

    @Test
    void bundleReplacesTheDefaultJdkTrust() throws Exception {
        TrustManagerFactory jdkDefault =
                TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        jdkDefault.init((KeyStore) null);
        TrustManager[] partner = sslBundles.getBundle("partner").getManagers().getTrustManagers();

        assertThat(trustedIssuers(jdkDefault.getTrustManagers())).isGreaterThan(1);
        assertThat(trustedIssuers(partner)).isEqualTo(1);
    }

    @Test
    void loadingAMissingTruststoreSilentlyTrustsNobody() throws Exception {
        KeyStore trustStore = KeyStore.getInstance("PKCS12");
        // A wrong path makes getResourceAsStream return null, and load(null, ...) is legal
        trustStore.load(getClass().getResourceAsStream("ssl/truststore.p12"), "changeit".toCharArray());

        assertThat(trustStore.size()).isZero();

        RestTemplate trustsNobody = restTemplateUsing(SslStoreBundle.of(null, null, trustStore));
        String url = TestPki.url(server) + "/status";
        assertThatThrownBy(() -> trustsNobody.getForObject(url, String.class))
                .hasStackTraceContaining("the trustAnchors parameter must be non-empty");
    }

    @Test
    void bundleWithAMissingFileStopsTheApplicationAtStartup() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(SslAutoConfiguration.class))
                .withBean(RestClient.Builder.class, RestClient::builder)
                .withUserConfiguration(PartnerTlsConfig.class)
                .withPropertyValues(
                        "spring.ssl.bundle.pem.partner.truststore.certificate=file:does-not-exist.pem")
                .run(context -> assertThat(context).getFailure()
                        .hasStackTraceContaining("does-not-exist.pem"));
    }

    private static RestTemplate restTemplateTrusting(String certificatePem) {
        return restTemplateUsing(
                new PemSslStoreBundle(null, PemSslStoreDetails.forCertificate(certificatePem)));
    }

    private static RestTemplate restTemplateUsing(SslStoreBundle stores) {
        SslBundle bundle = SslBundle.of(stores);
        return new RestTemplate(ClientHttpRequestFactoryBuilder.detect()
                .build(HttpClientSettings.ofSslBundle(bundle)));
    }

    private static long trustedIssuers(TrustManager[] managers) {
        return Arrays.stream(managers)
                .filter(X509TrustManager.class::isInstance)
                .map(X509TrustManager.class::cast)
                .mapToLong(manager -> manager.getAcceptedIssuers().length)
                .sum();
    }
}
