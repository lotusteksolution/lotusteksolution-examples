package com.lotustek.loom;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class BlockingHttpFanOut {

    private final HttpClient httpClient;

    public BlockingHttpFanOut(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public List<String> fetchAll(List<URI> endpoints) throws InterruptedException, ExecutionException {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<String>> futures = new ArrayList<>(endpoints.size());
            for (URI endpoint : endpoints) {
                futures.add(executor.submit(() -> fetchSingle(endpoint)));
            }

            List<String> bodies = new ArrayList<>(endpoints.size());
            for (Future<String> future : futures) {
                bodies.add(future.get());
            }
            return bodies;
        }
    }

    private String fetchSingle(URI endpoint) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(endpoint)
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) {
            throw new IOException("HTTP " + response.statusCode() + " from " + endpoint);
        }
        return response.body();
    }
}
