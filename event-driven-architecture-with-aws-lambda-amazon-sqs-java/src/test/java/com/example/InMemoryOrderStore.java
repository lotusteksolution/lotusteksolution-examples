package com.example;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

class InMemoryOrderStore implements OrderStore {

    final Set<String> savedIds = new LinkedHashSet<>();
    final List<String> attempts = new ArrayList<>();

    @Override
    public boolean saveIfNew(OrderPlaced order) {
        attempts.add(order.orderId());
        return savedIds.add(order.orderId());
    }
}
