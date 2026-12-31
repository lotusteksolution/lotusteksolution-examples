package com.example.payments;

import java.math.BigDecimal;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service
@Primary // the default PaymentService for the whole application
public class PayPalPaymentService implements PaymentService {

    @Override
    public String processPayment(BigDecimal amount) {
        return "PayPal payment of $" + amount;
    }
}
