package com.lotusteksolution.upgrade;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.properties.migrator.fail=on-warning"
)
@AutoConfigureRestTestClient
class UpgradeStatusControllerTest {

    @Autowired
    private RestTestClient restTestClient;

    @Test
    void statusEndpointReturnsRabbitConfigAndForwardedUrl() {
        restTestClient.get()
                .uri("/api/status")
                .header("X-Forwarded-Proto", "https")
                .header("X-Forwarded-Host", "gateway.example.com")
                .header("X-Forwarded-Prefix", "/billing")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.publicUrl").isEqualTo("https://gateway.example.com/billing/api/status")
                .jsonPath("$.rabbitHost").isEqualTo("localhost")
                .jsonPath("$.rabbitPort").isEqualTo(5672);
    }
}
