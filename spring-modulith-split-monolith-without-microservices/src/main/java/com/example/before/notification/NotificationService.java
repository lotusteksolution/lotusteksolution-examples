package com.example.before.notification;

import java.util.UUID;

import com.example.before.order.internal.OrderRepository;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final OrderRepository orders;
    private final EmailSender email;

    public NotificationService(OrderRepository orders, EmailSender email) {
        this.orders = orders;
        this.email = email;
    }

    public void confirmOrder(UUID orderId) {
        email.send(orders.findEmail(orderId), "Order " + orderId + " confirmed");
    }
}
