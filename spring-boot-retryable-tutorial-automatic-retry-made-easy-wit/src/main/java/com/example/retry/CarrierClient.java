package com.example.retry;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class CarrierClient {

    private final RestClient restClient;

    public CarrierClient(RestClient.Builder builder,
                         @Value("${carrier.base-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    @Retryable(
            includes = {HttpServerErrorException.class, ResourceAccessException.class},
            maxRetriesString = "${carrier.retry.max-retries}",
            delayString = "${carrier.retry.delay}",
            jitterString = "${carrier.retry.jitter}",
            multiplier = 2,
            maxDelay = 5000)
    public ShippingRate fetchRate(String zip) {
        return restClient.get()
                .uri("/carrier/rates/{zip}", zip)
                .retrieve()
                .body(ShippingRate.class);
    }
}
