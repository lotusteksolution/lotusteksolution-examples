package com.example.shop;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Repository;

@Repository
public class OrderHistory {

    private final List<Order> orders = new CopyOnWriteArrayList<>();

    public void save(Order order) {
        orders.add(order);
    }

    public BigDecimal totalSpentBy(String customer) {
        return orders.stream()
                .filter(order -> order.customer().equals(customer))
                .map(Order::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
