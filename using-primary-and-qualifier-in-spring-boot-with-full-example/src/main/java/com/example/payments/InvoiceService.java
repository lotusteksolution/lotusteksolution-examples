package com.example.payments;

import java.math.BigDecimal;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    @Qualifier("creditCardPaymentService")
    private final PaymentService paymentService;

    public String payInvoice(BigDecimal amount) {
        return paymentService.processPayment(amount);
    }
}
