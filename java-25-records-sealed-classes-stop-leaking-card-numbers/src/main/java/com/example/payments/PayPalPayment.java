package com.example.payments;

import com.fasterxml.jackson.annotation.JsonTypeName;

@JsonTypeName("paypal")
public record PayPalPayment(String email) implements PaymentMethod {

    public PayPalPayment {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("email must contain @");
        }
    }
}
