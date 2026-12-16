package com.lotusteksolution.orders.before;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import com.lotusteksolution.orders.Reservation;
import com.lotusteksolution.orders.StockLevel;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class LegacyInventoryClient {

    private final RestTemplate restTemplate;

    public LegacyInventoryClient(RestTemplateBuilder builder,
            @Value("${inventory.base-url}") String baseUrl) {
        this.restTemplate = builder
                .rootUri(baseUrl)
                .connectTimeout(Duration.ofSeconds(2))
                .readTimeout(Duration.ofSeconds(5))
                .errorHandler(new InventoryErrorHandler())
                .build();
    }

    public StockLevel getStock(String sku) {
        return restTemplate.getForObject("/stock/{sku}", StockLevel.class, sku);
    }

    public List<StockLevel> listStock(String warehouse) {
        return restTemplate.exchange("/stock?warehouse={warehouse}", HttpMethod.GET, null,
                new ParameterizedTypeReference<List<StockLevel>>() {}, warehouse).getBody();
    }

    public Reservation reserve(String sku, int quantity) {
        return restTemplate.postForObject("/reservations",
                Map.of("sku", sku, "quantity", quantity), Reservation.class);
    }

    public void cancel(String reservationId) {
        restTemplate.delete("/reservations/{id}", reservationId);
    }
}
