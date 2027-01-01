package com.example.orders;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final Map<Long, Order> orders = new ConcurrentSkipListMap<>(Map.of(
            1L, new Order(1, "Mechanical keyboard", Order.Status.PAID),
            2L, new Order(2, "USB-C dock", Order.Status.SHIPPED)));

    public List<Order> findAll() {
        return List.copyOf(orders.values());
    }

    public Order find(long id) {
        Order order = orders.get(id);
        if (order == null) {
            throw new OrderNotFoundException(id);
        }
        return order;
    }

    public Order cancel(long id) {
        find(id);
        return orders.computeIfPresent(id, (key, order) -> {
            if (order.status() == Order.Status.SHIPPED) {
                throw new OrderAlreadyShippedException(key);
            }
            return new Order(key, order.item(), Order.Status.CANCELLED);
        });
    }
}
