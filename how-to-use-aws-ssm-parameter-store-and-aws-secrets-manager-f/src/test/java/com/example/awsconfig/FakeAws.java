package com.example.awsconfig;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** A tiny HTTP server that answers the three AWS calls the app makes, and counts them. */
class FakeAws implements AutoCloseable {

    private static final int PAGE_SIZE = 10;

    final Map<String, String> parameters = new ConcurrentHashMap<>();
    final Map<String, String> secrets = new ConcurrentHashMap<>();
    final AtomicInteger parameterCalls = new AtomicInteger();
    final AtomicInteger pathCalls = new AtomicInteger();
    final AtomicInteger secretCalls = new AtomicInteger();
    volatile boolean down;

    private final JsonMapper json = JsonMapper.builder().build();
    private final HttpServer server;

    FakeAws() {
        try {
            server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        server.createContext("/", this::handle);
        server.start();
    }

    String url() {
        return "http://localhost:" + server.getAddress().getPort();
    }

    void putDbSecret(String id, String username, String password) {
        secrets.put(id, json.writeValueAsString(
                Map.of("username", username, "password", password, "engine", "postgres")));
    }

    private void handle(HttpExchange exchange) throws IOException {
        JsonNode body = json.readTree(exchange.getRequestBody().readAllBytes());
        String target = exchange.getRequestHeaders().getFirst("X-Amz-Target");
        switch (target) {
            case "AmazonSSM.GetParameter" -> {
                parameterCalls.incrementAndGet();
                String name = body.get("Name").asString();
                if (down) {
                    error(exchange, "AccessDeniedException");
                } else if (!parameters.containsKey(name)) {
                    error(exchange, "ParameterNotFound");
                } else {
                    ok(exchange, Map.of("Parameter", parameter(name)));
                }
            }
            case "AmazonSSM.GetParametersByPath" -> {
                pathCalls.incrementAndGet();
                List<String> names = new TreeMap<>(parameters).keySet().stream()
                        .filter(n -> n.startsWith(body.get("Path").asString() + "/")).toList();
                int from = body.has("NextToken") ? Integer.parseInt(body.get("NextToken").asString()) : 0;
                int to = Math.min(from + PAGE_SIZE, names.size());
                var page = names.subList(from, to).stream().map(this::parameter).toList();
                ok(exchange, to < names.size()
                        ? Map.of("Parameters", page, "NextToken", String.valueOf(to))
                        : Map.of("Parameters", page));
            }
            case "secretsmanager.GetSecretValue" -> {
                secretCalls.incrementAndGet();
                String id = body.get("SecretId").asString();
                if (down) {
                    error(exchange, "AccessDeniedException");
                } else {
                    ok(exchange, Map.of("Name", id, "SecretString", secrets.get(id)));
                }
            }
            default -> error(exchange, "UnknownOperationException");
        }
    }

    private Map<String, String> parameter(String name) {
        return Map.of("Name", name, "Type", "String", "Value", parameters.get(name));
    }

    private void ok(HttpExchange exchange, Object body) throws IOException {
        send(exchange, 200, body);
    }

    private void error(HttpExchange exchange, String type) throws IOException {
        send(exchange, 400, Map.of("__type", type, "message", type));
    }

    private void send(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] bytes = json.writeValueAsString(body).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/x-amz-json-1.1");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
