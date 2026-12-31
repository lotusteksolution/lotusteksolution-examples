package com.lotusteksolution.orders;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderQueue queue;

    public OrderController(OrderQueue queue) {
        this.queue = queue;
    }

    @PostMapping
    public ResponseEntity<Void> place(@RequestBody NewOrder order) {
        HttpStatus status = queue.add(order.item()) ? HttpStatus.ACCEPTED : HttpStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status).build();
    }

    @PostMapping("/next")
    public ResponseEntity<NewOrder> takeNext() {
        return queue.next()
                .map(item -> ResponseEntity.ok(new NewOrder(item)))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    public record NewOrder(String item) {
    }
}
