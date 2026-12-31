package com.example;

public interface OrderStore {

    /** Returns true if the order is new, false if it was already saved. */
    boolean saveIfNew(OrderPlaced order);
}
