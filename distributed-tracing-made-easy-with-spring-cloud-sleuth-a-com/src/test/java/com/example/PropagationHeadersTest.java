package com.example;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.orders.OrderServiceApplication;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.web.client.RestClient;

/** Records the headers the order service sends to the service behind it. */
class PropagationHeadersTest {

    private final AtomicReference<Headers> received = new AtomicReference<>();
    private HttpServer downstream;

    @BeforeEach
    void startDownstream() throws Exception {
        downstream = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        downstream.createContext("/stock", exchange -> {
            received.set(exchange.getRequestHeaders());
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, 1);
            exchange.getResponseBody().write("7".getBytes(StandardCharsets.UTF_8));
            exchange.close();
        });
        downstream.start();
    }

    @AfterEach
    void stopDownstream() {
        downstream.stop(0);
    }

    @Test
    void sendsOnlyW3cByDefault() {
        orderWithProfiles("orders");

        assertThat(received.get().getFirst("traceparent")).matches("00-[0-9a-f]{32}-[0-9a-f]{16}-01");
        assertThat(received.get()).doesNotContainKeys("B3", "X-b3-traceid");
    }

    @Test
    void mixedProfileAlsoSendsTheHeaderSleuthReads() {
        orderWithProfiles("orders", "mixed");

        String traceId = received.get().getFirst("traceparent").split("-")[1];
        assertThat(received.get().getFirst("b3")).startsWith(traceId);
    }

    private void orderWithProfiles(String... profiles) {
        try (ConfigurableApplicationContext app = new SpringApplicationBuilder(OrderServiceApplication.class)
                .profiles(profiles)
                .run("--server.port=0", "--management.tracing.export.zipkin.enabled=false",
                        "--stock.url=http://localhost:" + downstream.getAddress().getPort())) {
            String port = app.getEnvironment().getProperty("local.server.port");
            RestClient.create("http://localhost:" + port).get().uri("/orders/book-1")
                    .retrieve().toBodilessEntity();
        }
    }
}
