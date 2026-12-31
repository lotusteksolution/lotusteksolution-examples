package com.example.shop.order.internal;

import java.util.Map;
import java.util.UUID;

import com.example.shop.order.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class OrderController {

    private final OrderService orders;

    OrderController(OrderService orders) {
        this.orders = orders;
    }

    record PlaceOrder(String sku, int quantity, String email) {
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, UUID> place(@RequestBody PlaceOrder request) {
        return Map.of("id", orders.place(request.sku(), request.quantity(), request.email()));
    }
}
