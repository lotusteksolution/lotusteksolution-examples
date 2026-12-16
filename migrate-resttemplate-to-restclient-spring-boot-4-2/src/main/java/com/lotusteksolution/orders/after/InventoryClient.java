package com.lotusteksolution.orders.after;

import java.util.List;
import java.util.Map;

import com.lotusteksolution.orders.Reservation;
import com.lotusteksolution.orders.StockLevel;
import com.lotusteksolution.orders.StockNotFoundException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class InventoryClient {

    private final RestClient restClient;

    public InventoryClient(RestClient.Builder builder,
            @Value("${inventory.base-url}") String baseUrl) {
        this.restClient = builder
                .baseUrl(baseUrl)
                .defaultStatusHandler(HttpStatus.NOT_FOUND::isSameCodeAs, (request, response) -> {
                    throw new StockNotFoundException("Nothing found at " + request.getURI().getPath());
                })
                .build();
    }

    public StockLevel getStock(String sku) {
        return restClient.get()
                .uri("/stock/{sku}", sku)
                .retrieve()
                .body(StockLevel.class);
    }

    public List<StockLevel> listStock(String warehouse) {
        return restClient.get()
                .uri("/stock?warehouse={warehouse}", warehouse)
                .retrieve()
                .body(new ParameterizedTypeReference<List<StockLevel>>() {});
    }

    public Reservation reserve(String sku, int quantity) {
        return restClient.post()
                .uri("/reservations")
                .body(Map.of("sku", sku, "quantity", quantity))
                .retrieve()
                .body(Reservation.class);
    }

    public void cancel(String reservationId) {
        restClient.delete()
                .uri("/reservations/{id}", reservationId)
                .retrieve()
                .toBodilessEntity();
    }
}
