package com.example.breaker;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sun.net.httpserver.HttpServer;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreaker.State;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.HttpClientErrorException;

@SpringBootTest
@AutoConfigureMockMvc
class InventoryCircuitBreakerTest {

    static final AtomicInteger hits = new AtomicInteger();
    static final ExecutorService serverThreads = Executors.newCachedThreadPool();
    static final HttpServer inventory = startInventory();
    static volatile int status;
    static volatile long delayMs;

    @Autowired InventoryClient client;
    @Autowired CircuitBreakerRegistry registry;
    @Autowired MockMvc mvc;

    CircuitBreaker breaker;

    @DynamicPropertySource
    static void inventoryUrl(DynamicPropertyRegistry properties) {
        properties.add("inventory.base-url", () -> "http://localhost:" + inventory.getAddress().getPort());
    }

    @BeforeEach
    void healthyServiceAndClosedBreaker() {
        breaker = registry.circuitBreaker("inventory");
        breaker.reset();
        hits.set(0);
        status = 200;
        delayMs = 0;
    }

    @AfterAll
    static void stopInventory() {
        inventory.stop(0);
        serverThreads.shutdownNow();
    }

    @Test
    void opensAfterFiveFailuresAndStopsCallingTheService() {
        status = 500;

        for (int i = 0; i < 20; i++) {
            assertThat(client.getStock("book-1")).isEqualTo(Stock.unknown("book-1"));
        }

        assertThat(breaker.getState()).isEqualTo(State.OPEN);
        assertThat(hits).hasValue(5);
    }

    @Test
    void slowAnswersOpenTheBreakerEvenWhenTheySucceed() throws Exception {
        delayMs = 1200;

        // Five requests at once, as in a real web app
        Callable<Stock> request = () -> client.getStock("book-1");

        for (var call : serverThreads.invokeAll(Collections.nCopies(5, request))) {
            assertThat(call.get().available()).isEqualTo(7);
        }

        assertThat(breaker.getState()).isEqualTo(State.OPEN);
    }

    @Test
    void readTimeoutReturnsTheFallback() {
        delayMs = 3000;

        assertThat(client.getStock("book-1")).isEqualTo(Stock.unknown("book-1"));
        assertThat(breaker.getMetrics().getNumberOfFailedCalls()).isEqualTo(1);
    }

    @Test
    void notFoundNeitherOpensTheBreakerNorHitsTheFallback() throws Exception {
        status = 404;

        for (int i = 0; i < 10; i++) {
            assertThatThrownBy(() -> client.getStock("typo"))
                    .isInstanceOf(HttpClientErrorException.NotFound.class);
        }

        assertThat(breaker.getState()).isEqualTo(State.CLOSED);
        assertThat(hits).hasValue(10);
        mvc.perform(get("/products/typo/stock")).andExpect(status().isNotFound());
    }

    @Test
    void withoutIgnoreExceptionsA404CountsAsAFailure() {
        CircuitBreaker plain = CircuitBreaker.of("plain", CircuitBreakerConfig.custom()
                .slidingWindowSize(5)
                .build());
        var notFound = HttpClientErrorException.create(
                HttpStatus.NOT_FOUND, "Not Found", HttpHeaders.EMPTY, new byte[0], null);

        for (int i = 0; i < 5; i++) {
            assertThatThrownBy(() -> plain.executeSupplier(() -> { throw notFound; })).isSameAs(notFound);
        }

        assertThat(plain.getState()).isEqualTo(State.OPEN);
    }

    @Test
    void closesAgainAfterThreeGoodTrialCalls() {
        breaker.transitionToOpenState();
        breaker.transitionToHalfOpenState();

        for (int i = 0; i < 3; i++) {
            assertThat(client.getStock("book-1").available()).isEqualTo(7);
        }

        assertThat(breaker.getState()).isEqualTo(State.CLOSED);
    }

    @Test
    void actuatorShowsTheBreakerState() throws Exception {
        breaker.transitionToOpenState();

        mvc.perform(get("/actuator/circuitbreakers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.circuitBreakers.inventory.state").value("OPEN"));
    }

    private static HttpServer startInventory() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            server.setExecutor(serverThreads);
            server.createContext("/stock/", exchange -> {
                hits.incrementAndGet();
                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                byte[] body = "{\"sku\":\"book-1\",\"available\":7}".getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(status, body.length);
                exchange.getResponseBody().write(body);
                exchange.close();
            });
            server.start();
            return server;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
