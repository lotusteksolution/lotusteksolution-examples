package com.lotusteksolution.orders;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalManagementPort;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

@ActiveProfiles("prod")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = {"management.server.port=0", "OPS_PASSWORD=from-the-environment"})
class ManagementPortTest {

    @LocalServerPort
    int appPort;

    @LocalManagementPort
    int managementPort;

    @Test
    void publicPortServesProbesButNoActuator() {
        RestTestClient app = client(appPort);
        app.get().uri("/livez").exchange().expectStatus().isOk();
        app.get().uri("/readyz").exchange().expectStatus().isOk();
        app.get().uri("/actuator/health").exchange().expectStatus().isForbidden();
        app.get().uri("/actuator/metrics").exchange().expectStatus().isForbidden();
    }

    @Test
    void managementPortStillAsksForALogin() {
        RestTestClient management = client(managementPort);
        management.get().uri("/actuator/health").exchange().expectStatus().isOk();
        management.get().uri("/actuator/metrics").exchange().expectStatus().isUnauthorized();
        management.get().uri("/actuator/metrics")
                .headers(headers -> headers.setBasicAuth("ops", "from-the-environment"))
                .exchange().expectStatus().isOk();
    }

    private static RestTestClient client(int port) {
        return RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }
}
