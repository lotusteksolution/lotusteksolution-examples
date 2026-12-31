package com.example.mtls;

import java.nio.file.Path;
import java.time.Duration;

import com.example.mtls.service.SecureApiClient;
import io.netty.pkitesting.X509Bundle;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@DirtiesContext
@SuppressWarnings("removal")
class CertificateRenewalTest {

    @TempDir
    static Path dir;

    static X509Bundle ca;
    static ConfigurableApplicationContext partner;

    @Autowired
    SecureApiClient secureApiClient;

    @Autowired
    SslBundles sslBundles;

    @Value("${external.secure-api-url}")
    String secureApiUrl;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) throws Exception {
        ca = LocalCertificates.writeTo(dir);
        partner = TestPki.startPartner(dir);
        TestPki.useCertificates(registry, dir, partner);
        registry.add("spring.ssl.bundle.watch.file.quiet-period", () -> "200ms");
    }

    @AfterAll
    static void stopPartner() {
        partner.close();
    }

    @Test
    void renewedCertificateIsUsedWithoutRestart() throws Exception {
        // The usual setup: read the bundle once, when the bean is created
        RestTemplate readOnce = new RestTemplate(ClientHttpRequestFactoryBuilder.detect()
                .build(HttpClientSettings.ofSslBundle(sslBundles.getBundle("partner"))));
        assertThat(secureApiClient.callSecureEndpoint()).isEqualTo("Hello, CN=orders-service");

        TestPki.write(dir, "client", TestPki.newClientCertificate(ca, "orders-service-renewed"));

        await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
                assertThat(secureApiClient.callSecureEndpoint())
                        .isEqualTo("Hello, CN=orders-service-renewed"));
        assertThat(readOnce.getForObject(secureApiUrl, String.class))
                .isEqualTo("Hello, CN=orders-service");
    }
}
