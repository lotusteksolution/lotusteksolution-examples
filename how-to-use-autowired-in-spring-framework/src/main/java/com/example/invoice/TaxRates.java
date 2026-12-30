package com.example.invoice;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class TaxRates {

    // Example rates, not tax advice
    private static final Map<String, BigDecimal> RATES = Map.of(
            "DE", new BigDecimal("0.19"),
            "FR", new BigDecimal("0.20"));

    public BigDecimal rateFor(String country) {
        return RATES.getOrDefault(country, BigDecimal.ZERO);
    }
}
