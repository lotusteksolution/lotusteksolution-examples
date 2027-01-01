package com.lotustek.orders;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/orders")
class OrderController {

    record OrderView(Long id, String product, BigDecimal total) {
        static OrderView of(Order order) {
            return new OrderView(order.getId(), order.getProduct(), order.getTotal());
        }
    }

    record CreateOrder(String product, BigDecimal total) {}

    private final OrderRepository orders;

    OrderController(OrderRepository orders) {
        this.orders = orders;
    }

    @GetMapping
    List<OrderView> mine(@AuthenticationPrincipal Jwt jwt) {
        return orders.findByOwnerId(jwt.getSubject()).stream()
            .map(OrderView::of)
            .toList();
    }

    @GetMapping("/{id}")
    OrderView one(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return orders.findByIdAndOwnerId(id, jwt.getSubject())
            .map(OrderView::of)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    OrderView create(@RequestBody CreateOrder body, @AuthenticationPrincipal Jwt jwt) {
        var saved = orders.save(new Order(jwt.getSubject(), body.product(), body.total()));
        return OrderView.of(saved);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    List<OrderView> all() {
        return orders.findAll().stream().map(OrderView::of).toList();
    }
}
