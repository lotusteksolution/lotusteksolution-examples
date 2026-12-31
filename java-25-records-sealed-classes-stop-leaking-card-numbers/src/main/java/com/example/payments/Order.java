package com.example.payments;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public record Order(String orderId, List<OrderLine> lines, PaymentMethod paymentMethod) {

    public Order {
        Objects.requireNonNull(orderId, "orderId");
        Objects.requireNonNull(paymentMethod, "paymentMethod");
        lines = List.copyOf(lines);
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("an order needs at least one line");
        }
    }

    public BigDecimal total() {
        return lines.stream()
                .map(OrderLine::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Order withPaymentMethod(PaymentMethod newMethod) {
        return new Order(orderId, lines, newMethod);
    }
}
