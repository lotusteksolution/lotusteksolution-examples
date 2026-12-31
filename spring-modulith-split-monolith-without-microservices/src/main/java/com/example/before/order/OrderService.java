package com.example.before.order;

import java.util.UUID;

import com.example.before.inventory.internal.StockRepository;
import com.example.before.notification.NotificationService;
import com.example.before.order.internal.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final StockRepository stock;
    private final NotificationService notifications;

    public OrderService(OrderRepository orders, StockRepository stock, NotificationService notifications) {
        this.orders = orders;
        this.stock = stock;
        this.notifications = notifications;
    }

    @Transactional
    public UUID place(String sku, int quantity, String email) {
        if (!stock.take(sku, quantity)) {
            throw new IllegalStateException("Not enough stock for " + sku);
        }
        UUID id = UUID.randomUUID();
        orders.save(id, sku, quantity, email);
        notifications.confirmOrder(id);
        return id;
    }
}
