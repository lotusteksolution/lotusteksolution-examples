package com.example.cloudconfig;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** A tiny HTTP server that answers the two AWS calls Spring Cloud AWS makes at startup. */
class FakeAws implements AutoCloseable {

    private final Map<String, String> parameters = new ConcurrentHashMap<>();
    private final Map<String, String> secrets = new ConcurrentHashMap<>();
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

    FakeAws parameter(String name, String value) {
        parameters.put(name, value);
        return this;
    }

    FakeAws secret(String id, String value) {
        secrets.put(id, value);
        return this;
    }

    String url() {
        return "http://localhost:" + server.getAddress().getPort();
    }

    private void handle(HttpExchange exchange) throws IOException {
        JsonNode body = json.readTree(exchange.getRequestBody().readAllBytes());
        switch (exchange.getRequestHeaders().getFirst("X-Amz-Target")) {
            case "AmazonSSM.GetParametersByPath" -> {
                String path = body.get("Path").asString();
                String parent = path.endsWith("/") ? path : path + "/";
                List<Map<String, String>> found = parameters.entrySet().stream()
                        .filter(p -> p.getKey().startsWith(parent))
                        .map(p -> Map.of("Name", p.getKey(), "Type", "String", "Value", p.getValue()))
                        .toList();
                // Like AWS: a path without parameters is an empty list, not an error
                send(exchange, 200, Map.of("Parameters", found));
            }
            case "secretsmanager.GetSecretValue" -> {
                String id = body.get("SecretId").asString();
                if (secrets.containsKey(id)) {
                    send(exchange, 200, Map.of("Name", id, "SecretString", secrets.get(id)));
                } else {
                    error(exchange, "ResourceNotFoundException");
                }
            }
            default -> error(exchange, "UnknownOperationException");
        }
    }

    private void error(HttpExchange exchange, String type) throws IOException {
        send(exchange, 400, Map.of("__type", type, "message", type));
    }

    private void send(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] bytes = json.writeValueAsBytes(body);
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
