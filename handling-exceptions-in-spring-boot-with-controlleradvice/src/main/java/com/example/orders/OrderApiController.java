package com.example.orders;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderApiController {

    private final OrderService orders;

    public OrderApiController(OrderService orders) {
        this.orders = orders;
    }

    @GetMapping("/{id}")
    public Order find(@PathVariable long id) {
        return orders.find(id);
    }

    @PostMapping("/{id}/cancel")
    public Order cancel(@PathVariable long id) {
        return orders.cancel(id);
    }
}
