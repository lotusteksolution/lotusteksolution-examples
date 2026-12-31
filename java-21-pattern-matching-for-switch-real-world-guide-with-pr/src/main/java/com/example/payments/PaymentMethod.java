package com.example.payments;

public sealed interface PaymentMethod {

    record CreditCard(String lastFour, boolean corporate) implements PaymentMethod {}

    record PayPal(String email) implements PaymentMethod {}

    record BankTransfer(String iban) implements PaymentMethod {}
}
