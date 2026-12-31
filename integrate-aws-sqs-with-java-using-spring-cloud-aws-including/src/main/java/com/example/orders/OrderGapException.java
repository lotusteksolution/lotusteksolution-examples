package com.example.orders;

public class OrderGapException extends RuntimeException {

    public OrderGapException(OrderEvent event, int expected) {
        super("%s: got #%d %s but #%d has not been processed yet"
                .formatted(event.orderId(), event.sequence(), event.type(), expected));
    }
}
