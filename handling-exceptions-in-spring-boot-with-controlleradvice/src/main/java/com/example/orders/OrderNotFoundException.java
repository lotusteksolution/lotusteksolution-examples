package com.example.orders;

public class OrderNotFoundException extends RuntimeException {

    private final long orderId;

    public OrderNotFoundException(long orderId) {
        super("Order " + orderId + " does not exist");
        this.orderId = orderId;
    }

    public long getOrderId() {
        return orderId;
    }
}
