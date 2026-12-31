package com.example.payments;

import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
public sealed interface PaymentMethod
        permits CreditCardPayment, PayPalPayment, BankTransferPayment {
}
