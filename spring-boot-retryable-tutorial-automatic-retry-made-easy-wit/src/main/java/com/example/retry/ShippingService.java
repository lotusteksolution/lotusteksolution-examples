package com.example.retry;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

@Service
public class ShippingService {

    private static final Logger log = LoggerFactory.getLogger(ShippingService.class);
    private static final BigDecimal FLAT_RATE = new BigDecimal("9.99");

    private final CarrierClient carrierClient;

    public ShippingService(CarrierClient carrierClient) {
        this.carrierClient = carrierClient;
    }

    public ShippingRate rateFor(String zip) {
        try {
            return carrierClient.fetchRate(zip);
        } catch (HttpServerErrorException | ResourceAccessException ex) {
            log.warn("Carrier still down after all retries, using the flat rate: {}", ex.getMessage());
            return new ShippingRate(zip, FLAT_RATE, true);
        }
    }
}
