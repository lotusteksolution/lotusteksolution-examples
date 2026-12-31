package com.example;

public record OrderPlaced(String orderId, String customer, long amountCents) {

    public OrderPlaced {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("orderId is missing");
        }
        if (amountCents <= 0) {
            throw new IllegalArgumentException("amountCents must be positive");
        }
    }
}
