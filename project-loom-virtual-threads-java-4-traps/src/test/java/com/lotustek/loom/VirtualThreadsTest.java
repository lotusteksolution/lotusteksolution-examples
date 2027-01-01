package com.lotustek.loom;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VirtualThreadsTest {

    @Test
    void namedVirtualThreadIsAlwaysDaemonAndCompletesBeforeJoinReturns() throws Exception {
        NamedVirtualThreads runner = new NamedVirtualThreads();
        AtomicBoolean ran = new AtomicBoolean(false);

        NamedVirtualThreads.ThreadReport report = runner.runNamedTask("order-worker-1", () -> ran.set(true));

        assertTrue(ran.get());
        assertEquals("order-worker-1", report.name());
        assertTrue(report.virtual());
        assertTrue(report.daemon());
    }

    @Test
    void blockingHttpFanOutRunsAllRequestsConcurrentlyOnVirtualThreads() throws Exception {
        int requestCount = 24;
        CountDownLatch allRequestsInFlight = new CountDownLatch(requestCount);

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/items", exchange -> {
            allRequestsInFlight.countDown();
            try {
                boolean synced = allRequestsInFlight.await(5, TimeUnit.SECONDS);
                String body = synced ? "ok:" + exchange.getRequestURI().getQuery() : "timeout";
                byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(synced ? 200 : 504, bytes.length);
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(bytes);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                exchange.sendResponseHeaders(500, -1);
            }
        });
        server.start();

        try {
            int port = server.getAddress().getPort();
            List<URI> uris = new ArrayList<>(requestCount);
            for (int i = 0; i < requestCount; i++) {
                uris.add(URI.create("http://127.0.0.1:" + port + "/items?id=" + i));
            }

            try (BlockingHttpFanOut fanOut = new BlockingHttpFanOut()) {
                List<String> responses = fanOut.fetchAll(uris);

                assertEquals(requestCount, responses.size());
                assertEquals("ok:id=0", responses.getFirst());
                assertEquals("ok:id=23", responses.getLast());
            }
        } finally {
            server.stop(0);
        }
    }

    @Test
    void semaphoreCapsDownstreamConcurrencyWithoutPoolingVirtualThreads() throws Exception {
        int maxConcurrent = 4;
        int totalTasks = 24;
        RateLimitedGateway gateway = new RateLimitedGateway(maxConcurrent);

        List<Callable<String>> tasks = new ArrayList<>(totalTasks);
        for (int i = 0; i < totalTasks; i++) {
            int taskId = i;
            tasks.add(() -> {
                Thread.sleep(20);
                return "done-" + taskId;
            });
        }

        List<String> results = gateway.runAll(tasks);

        assertEquals(totalTasks, results.size());
        assertTrue(gateway.peakConcurrency() > 1, "Tasks should still run concurrently");
        assertTrue(gateway.peakConcurrency() <= maxConcurrent,
                "Peak concurrency exceeded limit: " + gateway.peakConcurrency());
    }

    @Test
    void scopedValueIsolatesRequestContextPerVirtualThreadAndUnbindsOnExit() throws Exception {
        RequestContextService service = new RequestContextService();
        List<RequestContextService.RequestContext> requests = List.of(
                new RequestContextService.RequestContext("tr-101", "north"),
                new RequestContextService.RequestContext("tr-102", "south"),
                new RequestContextService.RequestContext("tr-103", "west"));

        List<String> auditLines = service.handleBatch(requests);

        assertEquals(List.of(
                "north:tr-101:virtual=true",
                "south:tr-102:virtual=true",
                "west:tr-103:virtual=true"), auditLines);
        assertFalse(service.isContextBound(), "ScopedValue must unbind automatically outside its scope");
    }

    @Test
    void synchronizedDoesNotPinCarrierThreadsInJava25() throws Exception {
        int moreThanCarriers = Runtime.getRuntime().availableProcessors() + 8;
        MonitorPinningCheck check = new MonitorPinningCheck();

        int completed = check.runConcurrentlyInsideSynchronized(moreThanCarriers);

        assertEquals(moreThanCarriers, completed);
    }
}
