package com.example.payments;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

@Service
@CardPayment
public class CreditCardPaymentService implements PaymentService {

    @Override
    public String processPayment(BigDecimal amount) {
        return "Credit card payment of $" + amount;
    }
}
