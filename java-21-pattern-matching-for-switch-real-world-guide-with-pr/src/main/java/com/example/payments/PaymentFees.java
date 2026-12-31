package com.example.payments;

import com.example.payments.PaymentMethod.BankTransfer;
import com.example.payments.PaymentMethod.CreditCard;
import com.example.payments.PaymentMethod.PayPal;
import java.math.BigDecimal;

public class PaymentFees {

    private static final BigDecimal FREE_TRANSFER_FROM = new BigDecimal("1000");

    /** Type patterns: one case per payment method, no casts and no default. */
    public String label(PaymentMethod method) {
        return switch (method) {
            case CreditCard card -> "Card ending in " + card.lastFour();
            case PayPal payPal -> "PayPal (" + payPal.email() + ")";
            case BankTransfer transfer -> "Bank transfer from " + transfer.iban();
        };
    }

    /** Record patterns and guards: the rule reads the method and the amount together. */
    public BigDecimal fee(Payment payment) {
        return switch (payment) {
            case Payment(CreditCard card, var amount) when card.corporate() ->
                    Money.percent(amount, "1.5");
            case Payment(CreditCard card, var amount) ->
                    Money.percent(amount, "2.5");
            case Payment(PayPal payPal, var amount) ->
                    Money.percent(amount, "3.0").add(new BigDecimal("0.30"));
            case Payment(BankTransfer transfer, var amount)
                    when amount.compareTo(FREE_TRANSFER_FROM) >= 0 ->
                    new BigDecimal("0.00");
            case Payment(BankTransfer transfer, var amount) ->
                    new BigDecimal("1.00");
        };
    }

    /** Compiles without a default, and still crashes when method is null. */
    public String uncheckedLabel(UncheckedPayment payment) {
        return switch (payment) {
            case null -> "No payment";
            case UncheckedPayment(CreditCard card, var amount) -> "Card: " + amount;
            case UncheckedPayment(PayPal payPal, var amount) -> "PayPal: " + amount;
            case UncheckedPayment(BankTransfer transfer, var amount) -> "Transfer: " + amount;
        };
    }

    /** null is a normal value here (nothing chosen yet), so it gets its own case. */
    public String checkoutLabel(PaymentMethod selected) {
        return switch (selected) {
            case null -> "Choose a payment method";
            case PaymentMethod method -> label(method);
        };
    }
}
