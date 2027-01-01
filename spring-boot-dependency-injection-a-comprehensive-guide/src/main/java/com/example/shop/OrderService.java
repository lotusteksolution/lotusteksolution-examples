package com.example.shop;

import java.math.BigDecimal;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderHistory history;
    private final LoyaltyService loyalty;
    private final ApplicationEventPublisher events;

    public OrderService(OrderHistory history, LoyaltyService loyalty, ApplicationEventPublisher events) {
        this.history = history;
        this.loyalty = loyalty;
        this.events = events;
    }

    public Order place(String customer, BigDecimal price) {
        Order order = new Order(customer, loyalty.priceFor(customer, price));
        history.save(order);
        events.publishEvent(new OrderPlaced(order));
        return order;
    }
}
