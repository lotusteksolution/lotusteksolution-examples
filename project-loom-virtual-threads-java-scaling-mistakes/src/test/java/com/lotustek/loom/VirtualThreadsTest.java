package com.lotustek.loom;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VirtualThreadsTest {

    @Test
    void namedVirtualThreadsAreDaemonAndCompleteWhenJoined() throws Exception {
        NamedVirtualThreads runner = new NamedVirtualThreads();

        List<NamedVirtualThreads.ThreadSnapshot> snapshots = runner.runNamedBatch(10);

        assertEquals(10, snapshots.size());
        assertTrue(snapshots.stream().allMatch(NamedVirtualThreads.ThreadSnapshot::virtual));
        assertTrue(snapshots.stream().allMatch(NamedVirtualThreads.ThreadSnapshot::daemon));
        assertTrue(snapshots.stream().allMatch(s -> s.name().startsWith("order-worker-")));
    }

    @Test
    void blockingHttpFanOutFetchesLocalEndpointsConcurrently() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/items", exchange -> {
            try {
                Thread.sleep(50);
                byte[] body = ("ok:" + exchange.getRequestURI().getQuery()).getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, body.length);
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(body);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                exchange.sendResponseHeaders(500, -1);
            }
        });
        server.start();

        try (HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build()) {
            int port = server.getAddress().getPort();
            int count = 24;
            List<URI> uris = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                uris.add(URI.create("http://127.0.0.1:" + port + "/items?id=" + i));
            }

            Instant start = Instant.now();
            List<String> responses = new BlockingHttpFanOut(client).fetchAll(uris);
            long elapsedMs = Duration.between(start, Instant.now()).toMillis();

            assertEquals(count, responses.size());
            for (int i = 0; i < count; i++) {
                assertEquals("ok:id=" + i, responses.get(i));
            }
            // Sequential execution of 24 x 50ms calls would take at least 1200ms.
            assertTrue(elapsedMs < 1000, "Expected concurrent fan-out under 1000ms, took " + elapsedMs + "ms");
        } finally {
            server.stop(0);
        }
    }

    @Test
    void semaphoreCapsDownstreamConcurrencyWithoutPoolingVirtualThreads() throws Exception {
        int maxPermits = 6;
        RateLimitedGateway gateway = new RateLimitedGateway(maxPermits);

        List<String> results = gateway.executeAll(120, id -> () -> {
            Thread.sleep(15);
            return "job-" + id;
        });

        assertEquals(120, results.size());
        assertEquals("job-0", results.getFirst());
        assertEquals("job-119", results.getLast());
        assertTrue(gateway.peakInFlight() <= maxPermits,
                "Peak in-flight calls exceeded semaphore limit: " + gateway.peakInFlight());
        assertTrue(gateway.peakInFlight() >= 2,
                "Expected concurrent calls inside permit budget, peak was " + gateway.peakInFlight());
    }

    @Test
    void synchronizedAndReentrantLockUnmountBeyondCarrierCountOnJava25() throws Exception {
        MonitorPinningCheck check = new MonitorPinningCheck();
        int threadCount = Math.max(32, Runtime.getRuntime().availableProcessors() * 4);

        assertTrue(check.allUnmountedInsideSynchronized(threadCount, 3),
                "Virtual threads should unmount inside synchronized on Java 24+ (JEP 491)");
        assertTrue(check.allUnmountedInsideReentrantLock(threadCount, 3),
                "Virtual threads should unmount inside ReentrantLock on Java 21+");
    }

    @Test
    void scopedValueIsolatesContextPerVirtualThreadAndUnbindsOnExit() throws Exception {
        RequestContextService service = new RequestContextService();
        List<RequestContextService.RequestContext> requests = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            requests.add(new RequestContextService.RequestContext("req-" + i, "tenant-" + (i % 5)));
        }

        List<String> lines = service.handleRequests(requests);

        assertEquals(50, lines.size());
        for (int i = 0; i < 50; i++) {
            assertEquals("tenant-" + (i % 5) + ":req-" + i, lines.get(i));
        }
        assertFalse(service.isContextBound(), "ScopedValue must be unbound outside its dynamic scope");
    }
}
