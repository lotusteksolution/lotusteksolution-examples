package com.example.sesmail;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/** A tiny HTTP server that answers like the SES v2 SendEmail endpoint. */
class FakeSes implements AutoCloseable {

    private record Reply(int status, String errorType, String body, Duration delay) {
    }

    private static final Reply ACCEPTED =
            new Reply(200, null, "{\"MessageId\":\"fake-message-id\"}", Duration.ZERO);

    private final Queue<Reply> replies = new ConcurrentLinkedQueue<>();
    private final List<String> requests = new CopyOnWriteArrayList<>();
    private final ExecutorService threads = Executors.newCachedThreadPool();
    private final HttpServer server;

    FakeSes() {
        try {
            server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        server.setExecutor(threads);
        server.createContext("/v2/email/outbound-emails", this::handle);
        server.start();
    }

    URI endpoint() {
        return URI.create("http://127.0.0.1:" + server.getAddress().getPort());
    }

    /** JSON bodies of every SendEmail request that reached the server. */
    List<String> requests() {
        return requests;
    }

    void nextFailsWith(int status, String errorType, String message) {
        replies.add(new Reply(status, errorType, "{\"message\":\"" + message + "\"}", Duration.ZERO));
    }

    /** SES takes the email, but the answer comes back too late. */
    void nextAcceptsButAnswersAfter(Duration delay) {
        replies.add(new Reply(ACCEPTED.status(), null, ACCEPTED.body(), delay));
    }

    void reset() {
        replies.clear();
        requests.clear();
    }

    private void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            requests.add(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            Reply next = replies.poll();
            Reply reply = next != null ? next : ACCEPTED;
            Thread.sleep(reply.delay().toMillis());

            if (reply.errorType() != null) {
                exchange.getResponseHeaders().add("x-amzn-ErrorType", reply.errorType());
            }
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            byte[] body = reply.body().getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(reply.status(), body.length);
            exchange.getResponseBody().write(body);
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
