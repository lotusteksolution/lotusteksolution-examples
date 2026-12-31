package com.example.payments;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

@Service
public class DepositService {

    private final PaymentService paymentService;

    public DepositService(@CardPayment PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    public String holdDeposit(BigDecimal amount) {
        return paymentService.processPayment(amount);
    }
}
