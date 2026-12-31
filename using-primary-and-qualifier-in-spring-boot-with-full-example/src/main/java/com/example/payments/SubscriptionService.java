package com.example.payments;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class SubscriptionService {

    private final PaymentService paymentService;

    public SubscriptionService(@Qualifier("creditCardPaymentService") PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    public String renew(BigDecimal amount) {
        return paymentService.processPayment(amount);
    }
}
