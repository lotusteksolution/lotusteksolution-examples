package com.lotustek.bff;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProductPageBffTest {

    private static HttpServer catalogServer;
    private static HttpServer inventoryServer;
    private static HttpServer reviewsServer;

    private static final AtomicInteger catalogDelayMs = new AtomicInteger(0);
    private static final AtomicInteger inventoryDelayMs = new AtomicInteger(0);
    private static final AtomicInteger reviewsDelayMs = new AtomicInteger(0);
    private static final AtomicInteger reviewsStatus = new AtomicInteger(200);

    @LocalServerPort
    private int port;

    @BeforeAll
    static void startDownstreamStubs() throws IOException {
        catalogServer = startServer("/catalog/products/", path -> {
            sleepQuietly(catalogDelayMs.get());
            if (path.endsWith("/missing-sku")) {
                return new StubResponse(404, "{\"error\":\"not found\"}");
            }
            return new StubResponse(200, """
                    {
                      "id": "kb-75",
                      "name": "Mechanical Keyboard 75%",
                      "priceCents": 12900,
                      "description": "Hot-swappable tactile switches with aluminum frame.",
                      "internalCostCents": 4800
                    }
                    """);
        });

        inventoryServer = startServer("/inventory/", path -> {
            sleepQuietly(inventoryDelayMs.get());
            return new StubResponse(200, """
                    {
                      "productId": "kb-75",
                      "availableCount": 14,
                      "warehouseBinCode": "Aisle-7-Rack-B"
                    }
                    """);
        });

        reviewsServer = startServer("/reviews/", path -> {
            sleepQuietly(reviewsDelayMs.get());
            if (reviewsStatus.get() != 200) {
                return new StubResponse(reviewsStatus.get(), "{\"error\":\"service overloaded\"}");
            }
            return new StubResponse(200, """
                    [
                      {
                        "id": "rev-1",
                        "author": "Maya",
                        "rating": 5,
                        "comment": "Solid build and quiet stabilizers.",
                        "reviewerEmail": "maya@private.example"
                      }
                    ]
                    """);
        });
    }

    @AfterAll
    static void stopDownstreamStubs() {
        catalogServer.stop(0);
        inventoryServer.stop(0);
        reviewsServer.stop(0);
    }

    @DynamicPropertySource
    static void registerServiceUrls(DynamicPropertyRegistry registry) {
        registry.add("bff.services.catalog-url", () -> "http://localhost:" + catalogServer.getAddress().getPort());
        registry.add("bff.services.inventory-url", () -> "http://localhost:" + inventoryServer.getAddress().getPort());
        registry.add("bff.services.reviews-url", () -> "http://localhost:" + reviewsServer.getAddress().getPort());
        registry.add("bff.services.connect-timeout", () -> "300ms");
        registry.add("bff.services.read-timeout", () -> "350ms");
    }

    @BeforeEach
    void resetStubs() {
        catalogDelayMs.set(0);
        inventoryDelayMs.set(0);
        reviewsDelayMs.set(0);
        reviewsStatus.set(200);
    }

    @Test
    void aggregatesAllThreeServicesInParallelAndStripsInternalFields() {
        RestClient client = RestClient.create("http://localhost:" + port);
        // Warm up DispatcherServlet and HTTP client pool before timing
        client.get().uri("/bff/products/kb-75").retrieve().body(ProductPageView.class);

        catalogDelayMs.set(180);
        inventoryDelayMs.set(180);
        reviewsDelayMs.set(180);

        Instant start = Instant.now();
        ResponseEntity<String> rawResponse = client.get()
                .uri("/bff/products/kb-75")
                .retrieve()
                .toEntity(String.class);
        long elapsedMs = Duration.between(start, Instant.now()).toMillis();

        assertThat(rawResponse.getStatusCode().value()).isEqualTo(200);
        // Sequential would take 540ms+; parallel finishes in ~180ms
        assertThat(elapsedMs).isLessThan(450);
        // Internal fields must never leak to the browser
        assertThat(rawResponse.getBody())
                .doesNotContain("internalCostCents")
                .doesNotContain("warehouseBinCode")
                .doesNotContain("reviewerEmail");

        ProductPageView view = client.get()
                .uri("/bff/products/kb-75")
                .retrieve()
                .body(ProductPageView.class);

        assertThat(view).isNotNull();
        assertThat(view.degraded()).isFalse();
        assertThat(view.product().name()).isEqualTo("Mechanical Keyboard 75%");
        assertThat(view.inventory().status()).isEqualTo("OK");
        assertThat(view.inventory().data().availableCount()).isEqualTo(14);
        assertThat(view.reviews().status()).isEqualTo("OK");
        assertThat(view.reviews().data()).hasSize(1);
    }

    @Test
    void degradesGracefullyWhenReviewsServiceReturns503() {
        reviewsStatus.set(503);

        RestClient client = RestClient.create("http://localhost:" + port);
        ProductPageView view = client.get()
                .uri("/bff/products/kb-75")
                .retrieve()
                .body(ProductPageView.class);

        assertThat(view).isNotNull();
        assertThat(view.degraded()).isTrue();
        assertThat(view.product().name()).isEqualTo("Mechanical Keyboard 75%");
        assertThat(view.inventory().status()).isEqualTo("OK");
        assertThat(view.reviews().status()).isEqualTo("UNAVAILABLE");
        assertThat(view.reviews().data()).isEmpty();
    }

    @Test
    void degradesGracefullyWhenInventoryServiceTimesOut() {
        inventoryDelayMs.set(700); // exceeds 350ms read timeout

        RestClient client = RestClient.create("http://localhost:" + port);
        ProductPageView view = client.get()
                .uri("/bff/products/kb-75")
                .retrieve()
                .body(ProductPageView.class);

        assertThat(view).isNotNull();
        assertThat(view.degraded()).isTrue();
        assertThat(view.product().name()).isEqualTo("Mechanical Keyboard 75%");
        assertThat(view.inventory().status()).isEqualTo("UNAVAILABLE");
        assertThat(view.inventory().data()).isNull();
        assertThat(view.reviews().status()).isEqualTo("OK");
    }

    @Test
    void returns404WhenCriticalCatalogProductDoesNotExist() {
        RestClient client = RestClient.create("http://localhost:" + port);

        assertThatThrownBy(() -> client.get()
                .uri("/bff/products/missing-sku")
                .retrieve()
                .body(ProductPageView.class))
                .isInstanceOf(HttpClientErrorException.NotFound.class);
    }

    @FunctionalInterface
    private interface StubHandler {
        StubResponse handle(String path);
    }

    private record StubResponse(int status, String json) {}

    private static HttpServer startServer(String contextPath, StubHandler handler) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext(contextPath, exchange -> {
            StubResponse response = handler.handle(exchange.getRequestURI().getPath());
            byte[] body = response.json().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(response.status(), body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();
        return server;
    }

    private static void sleepQuietly(int ms) {
        if (ms <= 0) {
            return;
        }
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}
