package com.example.payments;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

@Service
public class CheckoutService {

    private final PaymentService paymentService;

    public CheckoutService(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    public String checkout(BigDecimal amount) {
        return paymentService.processPayment(amount);
    }
}
