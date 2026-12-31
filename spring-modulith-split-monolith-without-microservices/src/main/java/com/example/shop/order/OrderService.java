package com.example.shop.order;

import java.util.UUID;

import com.example.shop.inventory.Inventory;
import com.example.shop.order.internal.OrderRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final Inventory inventory;
    private final ApplicationEventPublisher events;

    public OrderService(OrderRepository orders, Inventory inventory, ApplicationEventPublisher events) {
        this.orders = orders;
        this.inventory = inventory;
        this.events = events;
    }

    @Transactional
    public UUID place(String sku, int quantity, String email) {
        inventory.reserve(sku, quantity);
        UUID id = UUID.randomUUID();
        orders.save(id, sku, quantity, email);
        events.publishEvent(new OrderPlaced(id, email));
        return id;
    }
}
