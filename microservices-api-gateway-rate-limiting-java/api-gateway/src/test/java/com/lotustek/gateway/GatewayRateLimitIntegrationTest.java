package com.lotustek.gateway;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class GatewayRateLimitIntegrationTest {

    private static HttpServer userBackend;
    private static HttpServer orderBackend;

    @Autowired
    private WebTestClient webTestClient;

    @BeforeAll
    static void startDownstreamServices() throws IOException {
        userBackend = startJsonServer("/users",
                """
                [{"id":1,"name":"Maya Patel","email":"maya@example.com"}]
                """);
        orderBackend = startJsonServer("/orders",
                """
                [{"id":1,"userId":1,"item":"Mechanical Keyboard","total":129.00}]
                """);
    }

    @AfterAll
    static void stopDownstreamServices() {
        if (userBackend != null) {
            userBackend.stop(0);
        }
        if (orderBackend != null) {
            orderBackend.stop(0);
        }
    }

    @DynamicPropertySource
    static void registerBackendUris(DynamicPropertyRegistry registry) {
        registry.add("USER_SERVICE_URI",
                () -> "http://localhost:" + userBackend.getAddress().getPort());
        registry.add("ORDER_SERVICE_URI",
                () -> "http://localhost:" + orderBackend.getAddress().getPort());
    }

    @Test
    void allowsBurstThenReturns429WhileIsolatingOtherClients() {
        for (int i = 0; i < 5; i++) {
            int expectedRemaining = 4 - i;
            webTestClient.get().uri("/users")
                    .header("X-Api-Key", "client-alpha")
                    .exchange()
                    .expectStatus().isOk()
                    .expectHeader().valueEquals("X-RateLimit-Remaining", String.valueOf(expectedRemaining))
                    .expectBody(String.class)
                    .value(body -> assertThat(body).contains("Maya Patel"));
        }

        // 6th immediate request exceeds the 5-token burst capacity
        webTestClient.get().uri("/users")
                .header("X-Api-Key", "client-alpha")
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.TOO_MANY_REQUESTS);

        // A different client has its own bucket and is unaffected
        webTestClient.get().uri("/users")
                .header("X-Api-Key", "client-beta")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .value(body -> assertThat(body).contains("Maya Patel"));
    }

    @Test
    void usesTrustedForwardedIpWhenApiKeyIsAbsent() {
        for (int i = 0; i < 5; i++) {
            webTestClient.get().uri("/users")
                    .header("X-Forwarded-For", "203.0.113.10")
                    .exchange()
                    .expectStatus().isOk();
        }

        webTestClient.get().uri("/users")
                .header("X-Forwarded-For", "203.0.113.10")
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.TOO_MANY_REQUESTS);

        // Another caller behind the same reverse proxy keeps its own bucket
        webTestClient.get().uri("/users")
                .header("X-Forwarded-For", "198.51.100.25")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void deniesMissingApiKeyOnOrdersRouteAndEnforcesTighterLimit() {
        // Empty key on strictApiKeyResolver returns 403 Forbidden
        webTestClient.get().uri("/orders")
                .exchange()
                .expectStatus().isForbidden();

        for (int i = 0; i < 3; i++) {
            webTestClient.get().uri("/orders")
                    .header("X-Api-Key", "order-client")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody(String.class)
                    .value(body -> assertThat(body).contains("Mechanical Keyboard"));
        }

        webTestClient.get().uri("/orders")
                .header("X-Api-Key", "order-client")
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    }

    @Test
    void refillsTokensAfterRefillPeriod() throws InterruptedException {
        for (int i = 0; i < 3; i++) {
            webTestClient.get().uri("/orders")
                    .header("X-Api-Key", "refill-client")
                    .exchange()
                    .expectStatus().isOk();
        }

        webTestClient.get().uri("/orders")
                .header("X-Api-Key", "refill-client")
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.TOO_MANY_REQUESTS);

        Thread.sleep(1_100);

        webTestClient.get().uri("/orders")
                .header("X-Api-Key", "refill-client")
                .exchange()
                .expectStatus().isOk();
    }

    private static HttpServer startJsonServer(String path, String jsonBody) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        byte[] bytes = jsonBody.getBytes(StandardCharsets.UTF_8);
        server.createContext(path, exchange -> {
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.start();
        return server;
    }
}
