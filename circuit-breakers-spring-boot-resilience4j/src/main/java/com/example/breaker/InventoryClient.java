package com.example.breaker;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Service
public class InventoryClient {

    private static final Logger log = LoggerFactory.getLogger(InventoryClient.class);

    private final RestClient restClient;

    public InventoryClient(RestClient.Builder builder, @Value("${inventory.base-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    @CircuitBreaker(name = "inventory", fallbackMethod = "stockFallback")
    public Stock getStock(String sku) {
        return restClient.get()
                .uri("/stock/{sku}", sku)
                .retrieve()
                .body(Stock.class);
    }

    // The breaker is open: the HTTP call was never made.
    private Stock stockFallback(String sku, CallNotPermittedException e) {
        log.debug("Breaker open, skipped the call for {}", sku);
        return Stock.unknown(sku);
    }

    // The service answered with a 5xx.
    private Stock stockFallback(String sku, HttpServerErrorException e) {
        log.warn("Inventory returned {} for {}", e.getStatusCode(), sku);
        return Stock.unknown(sku);
    }

    // Connection refused, or no answer before the timeout.
    private Stock stockFallback(String sku, ResourceAccessException e) {
        log.warn("Inventory unreachable for {}: {}", sku, e.getMessage());
        return Stock.unknown(sku);
    }
}
