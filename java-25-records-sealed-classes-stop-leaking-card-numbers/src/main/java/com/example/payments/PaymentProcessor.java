package com.example.payments;

import com.example.payments.PaymentResult.Approved;
import com.example.payments.PaymentResult.Declined;
import com.example.payments.PaymentResult.Pending;
import java.time.Clock;
import java.time.YearMonth;

public class PaymentProcessor {

    private final Clock clock;

    public PaymentProcessor(Clock clock) {
        this.clock = clock;
    }

    public PaymentResult process(Order order) {
        var total = order.total();
        return switch (order.paymentMethod()) {
            case CreditCardPayment(_, _, var expiry) when expiry.isBefore(YearMonth.now(clock)) ->
                    new Declined("card expired in " + expiry);
            case CreditCardPayment(var number, _, _) -> new Approved(total, "card " + number);
            case PayPalPayment(var email) -> new Approved(total, "PayPal " + email);
            case BankTransferPayment(var account, _) -> new Pending(total, "transfer from " + account);
        };
    }
}
