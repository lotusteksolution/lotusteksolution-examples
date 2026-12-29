package com.example.retry;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Stands in for the remote carrier: two 503 responses, then a success, over and over. */
@RestController
public class FlakyCarrierController {

    private final AtomicInteger calls = new AtomicInteger();

    @GetMapping("/carrier/rates/{zip}")
    public ResponseEntity<ShippingRate> rate(@PathVariable String zip) {
        if (calls.incrementAndGet() % 3 != 0) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
        return ResponseEntity.ok(new ShippingRate(zip, new BigDecimal("4.50"), false));
    }
}
