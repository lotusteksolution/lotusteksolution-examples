package com.example.shop;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

@Service
public class LoyaltyService {

    private static final BigDecimal GOLD_FROM = new BigDecimal("500");

    private final OrderHistory history;

    public LoyaltyService(OrderHistory history) {
        this.history = history;
    }

    public BigDecimal priceFor(String customer, BigDecimal price) {
        boolean gold = history.totalSpentBy(customer).compareTo(GOLD_FROM) >= 0;
        return gold ? price.multiply(new BigDecimal("0.90")) : price;
    }
}
