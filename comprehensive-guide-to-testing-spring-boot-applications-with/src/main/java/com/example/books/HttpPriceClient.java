package com.example.books;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class HttpPriceClient implements PriceClient {

    private final RestClient restClient;

    HttpPriceClient(@Value("${price-api.url}") String baseUrl) {
        this.restClient = RestClient.create(baseUrl);
    }

    @Override
    public BigDecimal priceFor(String title) {
        return restClient.get()
                .uri("/prices?title={title}", title)
                .retrieve()
                .body(BigDecimal.class);
    }
}
