package com.example.payments;

import com.example.payments.PaymentMethod.BankTransfer;
import com.example.payments.PaymentMethod.CreditCard;
import com.example.payments.PaymentMethod.PayPal;
import java.math.BigDecimal;

/** The "before" version: correct today, but nothing checks it when a type is added. */
public class InstanceofFees {

    public BigDecimal fee(Payment payment) {
        PaymentMethod method = payment.method();
        BigDecimal amount = payment.amount();
        if (method instanceof CreditCard) {
            CreditCard card = (CreditCard) method;
            if (card.corporate()) {
                return Money.percent(amount, "1.5");
            }
            return Money.percent(amount, "2.5");
        } else if (method instanceof PayPal) {
            return Money.percent(amount, "3.0").add(new BigDecimal("0.30"));
        } else if (method instanceof BankTransfer) {
            if (amount.compareTo(new BigDecimal("1000")) >= 0) {
                return new BigDecimal("0.00");
            }
            return new BigDecimal("1.00");
        }
        throw new IllegalArgumentException("Unsupported payment type");
    }
}
