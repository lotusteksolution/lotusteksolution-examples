package com.example.payments;

import java.math.BigDecimal;
import java.util.Objects;

public record Payment(PaymentMethod method, BigDecimal amount) {

    public Payment {
        Objects.requireNonNull(method, "method is required");
        Objects.requireNonNull(amount, "amount is required");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
    }
}
