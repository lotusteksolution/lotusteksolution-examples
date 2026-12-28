package com.example.shop;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** Runs the packaged services as separate processes on free ports. */
class Shop implements AutoCloseable {

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
    private final Map<String, Integer> ports = new HashMap<>();
    private final Map<String, Process> processes = new HashMap<>();

    Shop() throws IOException {
        for (String name : List.of("config-server", "eureka-server", "user-service", "order-service", "api-gateway")) {
            try (ServerSocket socket = new ServerSocket(0)) {
                ports.put(name, socket.getLocalPort());
            }
        }
    }

    void start(String name) throws IOException {
        ProcessBuilder builder = new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-jar", Path.of("..", name, "target", name + "-1.0.0.jar").toString(),
                "--server.port=" + ports.get(name),
                // Short intervals so the test does not wait for the 30-second defaults.
                "--eureka.client.registry-fetch-interval-seconds=1",
                "--eureka.client.initial-instance-info-replication-interval-seconds=1",
                "--eureka.server.response-cache-update-interval-ms=500",
                "--spring.cloud.loadbalancer.cache.ttl=1s");
        builder.environment().put("CONFIG_URL", url("config-server", ""));
        builder.environment().put("EUREKA_URL", url("eureka-server", "/eureka"));
        builder.redirectErrorStream(true)
                .redirectOutput(ProcessBuilder.Redirect.appendTo(Path.of("target", name + ".log").toFile()));
        processes.put(name, builder.start());
    }

    void kill(String name) throws InterruptedException {
        Process process = processes.remove(name);
        process.destroyForcibly();
        process.waitFor(10, TimeUnit.SECONDS);
    }

    /** Returns "status body", or the exception when nothing answered. */
    String get(String name, String path) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url(name, path)))
                    .timeout(Duration.ofSeconds(10)).build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() + " " + response.body();
        } catch (IOException e) {
            return e.toString();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return e.toString();
        }
    }

    private String url(String name, String path) {
        return "http://localhost:" + ports.get(name) + path;
    }

    @Override
    public void close() {
        processes.values().forEach(Process::destroyForcibly);
    }
}
