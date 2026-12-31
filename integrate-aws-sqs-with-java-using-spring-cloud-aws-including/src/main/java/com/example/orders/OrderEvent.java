package com.example.orders;

/** sequence is 1, 2, 3... per order, given out by the service that owns the order. */
public record OrderEvent(String orderId, int sequence, Type type) {

    public enum Type { CREATED, PAID, SHIPPED }
}
