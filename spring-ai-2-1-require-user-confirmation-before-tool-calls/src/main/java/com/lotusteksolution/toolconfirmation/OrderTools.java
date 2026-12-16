package com.lotusteksolution.toolconfirmation;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class OrderTools {

    private final OrderService orders;

    public OrderTools(OrderService orders) {
        this.orders = orders;
    }

    @Tool(description = "Get the status of an order")
    public String orderStatus(String orderId) {
        return orders.status(orderId);
    }

    @Tool(description = "Cancel an order. This cannot be undone.", requiresConfirmation = true)
    public String cancelOrder(String orderId) {
        return orders.cancel(orderId);
    }
}
