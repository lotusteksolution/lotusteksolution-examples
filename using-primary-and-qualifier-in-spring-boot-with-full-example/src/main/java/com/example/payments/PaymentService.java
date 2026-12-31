package com.example.payments;

import java.math.BigDecimal;

public interface PaymentService {

    String processPayment(BigDecimal amount);
}
