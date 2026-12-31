package com.example.payments;

import com.example.payments.PaymentResult.Approved;
import com.example.payments.PaymentResult.Declined;
import com.example.payments.PaymentResult.Pending;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;

public class MainApp {

    static String receipt(PaymentResult result) {
        return switch (result) {
            case Approved(var amount, var paidWith) -> "Paid " + amount + " with " + paidWith;
            case Pending(var amount, var waitingFor) -> "Waiting for " + amount + ", " + waitingFor;
            case Declined(var reason) -> "Declined: " + reason;
        };
    }

    public static void main(String[] args) {
        var lines = List.of(new OrderLine("KEYBOARD", 1, new BigDecimal("149.99")));
        var card = new CreditCardPayment("4111111111111111", "John Doe", "12/68");
        var order = new Order("ORD-1001", lines, card);
        var processor = new PaymentProcessor(Clock.systemDefaultZone());

        IO.println(order);
        IO.println(receipt(processor.process(order)));
        IO.println(receipt(processor.process(
                order.withPaymentMethod(new PayPalPayment("customer@example.com")))));
    }
}
