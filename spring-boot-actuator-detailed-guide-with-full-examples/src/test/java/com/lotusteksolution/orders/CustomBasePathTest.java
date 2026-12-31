package com.lotusteksolution.orders;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = "management.endpoints.web.base-path=/manage")
class CustomBasePathTest {

    @LocalServerPort
    int port;

    @Test
    void securityRulesFollowTheNewPath() {
        RestTestClient anonymous = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
        anonymous.get().uri("/manage/health").exchange().expectStatus().isOk();
        anonymous.get().uri("/manage/metrics").exchange().expectStatus().isUnauthorized();
    }
}
