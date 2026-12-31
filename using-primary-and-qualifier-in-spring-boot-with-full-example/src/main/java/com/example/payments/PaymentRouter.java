package com.example.payments;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class PaymentRouter {

    private final Map<String, PaymentService> services;

    public PaymentRouter(Map<String, PaymentService> services) {
        this.services = services;
    }

    public String pay(String method, BigDecimal amount) {
        PaymentService service = services.get(method + "PaymentService");
        if (service == null) {
            throw new IllegalArgumentException("Unknown payment method: " + method);
        }
        return service.processPayment(amount);
    }
}
