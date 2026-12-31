package com.example.payments;

import java.math.BigDecimal;

/** The same data as Payment, but nothing stops a missing method. Kept to show the crash. */
public record UncheckedPayment(PaymentMethod method, BigDecimal amount) {}
