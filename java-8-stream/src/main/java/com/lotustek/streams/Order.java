package com.lotustek.streams;

import java.util.List;

public record Order(
        String id,
        String customerEmail,
        OrderStatus status,
        List<OrderItem> items) {

    public int totalCents() {
        return items.stream()
                .mapToInt(OrderItem::lineTotalCents)
                .sum();
    }
}
