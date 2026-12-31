package com.example.shop.notification;

import com.example.shop.order.OrderPlaced;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class OrderConfirmation {

    private final EmailSender email;

    OrderConfirmation(EmailSender email) {
        this.email = email;
    }

    @ApplicationModuleListener
    void on(OrderPlaced event) {
        email.send(event.email(), "Order " + event.orderId() + " confirmed");
    }
}
