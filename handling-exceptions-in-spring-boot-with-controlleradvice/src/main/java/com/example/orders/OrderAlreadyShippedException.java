package com.example.orders;

public class OrderAlreadyShippedException extends RuntimeException {

    private final long orderId;

    public OrderAlreadyShippedException(long orderId) {
        super("Order " + orderId + " has already shipped and can't be cancelled");
        this.orderId = orderId;
    }

    public long getOrderId() {
        return orderId;
    }
}
