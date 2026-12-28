package com.example.clients;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/** A real HTTP server that answers slowly and records how many requests it handles at the same time. */
class FakeShopApi implements AutoCloseable {

    static final int DELAY_MS = 300;

    final AtomicInteger requests = new AtomicInteger();
    final AtomicBoolean ticksFinished = new AtomicBoolean();
    private final AtomicInteger active = new AtomicInteger();
    private final AtomicInteger peak = new AtomicInteger();
    private final ExecutorService threads = Executors.newCachedThreadPool();
    private final HttpServer server;

    FakeShopApi() {
        try {
            server = HttpServer.create(new InetSocketAddress("localhost", 0), 200);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        server.setExecutor(threads);
        json("/products/", DELAY_MS, 200, "{\"id\":1,\"name\":\"Mechanical keyboard\"}");
        json("/prices/", DELAY_MS, 200, "{\"amount\":89.5,\"currency\":\"EUR\"}");
        json("/stock/", DELAY_MS, 200, "{\"available\":12}");
        json("/missing", 0, 404, "{\"error\":\"no such product\"}");
        // Not counted: the clients give up on it long before it finishes
        server.createContext("/slow", exchange -> {
            sleep(4_000);
            exchange.close();
        });
        server.createContext("/ticks", this::ticks);
        server.start();
    }

    String url() {
        return "http://localhost:" + server.getAddress().getPort();
    }

    int peakConcurrency() {
        return peak.get();
    }

    void reset() {
        requests.set(0);
        peak.set(0);
        ticksFinished.set(false);
    }

    private void json(String path, int delayMs, int status, String body) {
        server.createContext(path, exchange -> {
            requests.incrementAndGet();
            peak.accumulateAndGet(active.incrementAndGet(), Math::max);
            sleep(delayMs);
            active.decrementAndGet();
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length);
            try (exchange) {
                exchange.getResponseBody().write(bytes);
            }
        });
    }

    /** Server-Sent Events: three ticks, one every 300 ms. */
    private void ticks(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "text/event-stream");
        exchange.sendResponseHeaders(200, 0);
        try (exchange) {
            for (int i = 1; i <= 3; i++) {
                exchange.getResponseBody().write(("data:tick-" + i + "\n\n").getBytes(StandardCharsets.UTF_8));
                exchange.getResponseBody().flush();
                sleep(DELAY_MS);
            }
            ticksFinished.set(true);
        }
    }

    private static void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void close() {
        server.stop(0);
        threads.shutdownNow();
    }
}
