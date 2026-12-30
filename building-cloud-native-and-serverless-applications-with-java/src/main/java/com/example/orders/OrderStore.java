package com.example.orders;

public interface OrderStore {

    /** Saves the order once. Returns false if this orderId was already saved. */
    boolean saveIfNew(Order order);
}
