package com.example.orders;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** For tests and local runs only: every Lambda instance has its own memory. */
public class InMemoryOrderStore implements OrderStore {

    private final Map<String, Order> orders = new ConcurrentHashMap<>();

    @Override
    public boolean saveIfNew(Order order) {
        return orders.putIfAbsent(order.orderId(), order) == null;
    }

    public int count() {
        return orders.size();
    }
}
