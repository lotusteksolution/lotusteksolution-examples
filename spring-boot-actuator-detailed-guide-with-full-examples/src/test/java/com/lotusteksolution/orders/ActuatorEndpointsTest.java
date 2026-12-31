package com.lotusteksolution.orders;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.micrometer.metrics.test.autoconfigure.AutoConfigureMetrics;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureMetrics
class ActuatorEndpointsTest {

    @LocalServerPort
    int port;

    @Autowired
    OrderQueue queue;

    RestTestClient anonymous;
    RestTestClient ops;

    @BeforeEach
    void setUp() {
        while (queue.next().isPresent()) {
            // empty the queue so tests do not affect each other
        }
        queue.setPaused(false);
        anonymous = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
        ops = anonymous.mutate().defaultHeaders(headers -> headers.setBasicAuth("ops", "local-only")).build();
    }

    @Test
    void anonymousSeesOnlyTheHealthStatus() {
        anonymous.get().uri("/actuator/health").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("UP")
                .jsonPath("$.components").doesNotExist();

        for (String id : new String[] {"info", "metrics", "prometheus", "loggers", "orderqueue"}) {
            anonymous.get().uri("/actuator/" + id).exchange().expectStatus().isUnauthorized();
        }
    }

    @Test
    void opsSeesHealthDetailsAndBuildInfo() {
        ops.get().uri("/actuator/health").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.components.orderQueue.details.waiting").isEqualTo(0);

        ops.get().uri("/actuator/info").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.build.version").isEqualTo("1.0.0")
                .jsonPath("$.app.description").exists();
    }

    @Test
    void fullQueueFailsReadinessButNotLiveness() {
        placeOrders(3);

        anonymous.get().uri("/actuator/health/readiness").exchange().expectStatus().isEqualTo(503);
        anonymous.get().uri("/actuator/health/liveness").exchange().expectStatus().isOk();

        anonymous.post().uri("/orders/next").exchange().expectStatus().isOk();
        anonymous.get().uri("/actuator/health/readiness").exchange().expectStatus().isOk();
    }

    @Test
    void ordersShowUpInPrometheus() {
        placeOrders(2);

        String body = ops.get().uri("/actuator/prometheus").exchange()
                .expectStatus().isOk()
                .expectBody(String.class).returnResult().getResponseBody();

        assertThat(body)
                .contains("orders_queue_size 2.0")
                .contains("orders_received_total{result=\"accepted\"}");
    }

    @Test
    void opsCanPauseTheQueue() {
        ops.post().uri("/actuator/orderqueue")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("paused", true))
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.paused").isEqualTo(true);

        anonymous.post().uri("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("item", "book"))
                .exchange()
                .expectStatus().isEqualTo(503);
    }

    @Test
    void opsCanChangeALogLevelWithoutARestart() {
        String logger = "/actuator/loggers/com.lotusteksolution.orders";

        ops.post().uri(logger)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("configuredLevel", "DEBUG"))
                .exchange()
                .expectStatus().isNoContent();

        ops.get().uri(logger).exchange()
                .expectBody().jsonPath("$.effectiveLevel").isEqualTo("DEBUG");
    }

    @Test
    void otherEndpointsAreClosedEvenForOps() {
        for (String id : new String[] {"env", "heapdump", "threaddump", "beans"}) {
            ops.get().uri("/actuator/" + id).exchange().expectStatus().isForbidden();
        }
    }

    private void placeOrders(int count) {
        for (int i = 0; i < count; i++) {
            anonymous.post().uri("/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("item", "book"))
                    .exchange()
                    .expectStatus().isAccepted();
        }
    }
}
