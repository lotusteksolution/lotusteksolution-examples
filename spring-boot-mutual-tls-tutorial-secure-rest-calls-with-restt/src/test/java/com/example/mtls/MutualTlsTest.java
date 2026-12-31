package com.example.mtls;

import java.nio.file.Path;

import com.example.mtls.service.SecureApiClient;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@DirtiesContext
class MutualTlsTest {

    @TempDir
    static Path dir;

    static ConfigurableApplicationContext partner;

    @Autowired
    SecureApiClient secureApiClient;

    @Autowired
    RestClient mtlsRestClient;

    @Value("${external.secure-api-url}")
    String secureApiUrl;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) throws Exception {
        LocalCertificates.writeTo(dir);
        partner = TestPki.startPartner(dir);
        TestPki.useCertificates(registry, dir, partner);
    }

    @AfterAll
    static void stopPartner() {
        partner.close();
    }

    @Test
    void partnerSeesOurCertificate() {
        assertThat(secureApiClient.callSecureEndpoint()).isEqualTo("Hello, CN=orders-service");
    }

    @Test
    void restClientSharesTheSameTlsSetup() {
        String body = mtlsRestClient.get().uri(secureApiUrl).retrieve().body(String.class);

        assertThat(body).isEqualTo("Hello, CN=orders-service");
    }
}
