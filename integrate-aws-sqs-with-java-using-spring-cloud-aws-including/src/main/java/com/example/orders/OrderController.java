package com.example.orders;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints for trying the example by hand. Protect or remove them in a real service. */
@RestController
public class OrderController {

    private final OrderEventPublisher publisher;
    private final OrderSteps steps;
    private final DeadLetters deadLetters;
    private final PaymentGateway payments;

    public OrderController(OrderEventPublisher publisher, OrderSteps steps,
            DeadLetters deadLetters, PaymentGateway payments) {
        this.publisher = publisher;
        this.steps = steps;
        this.deadLetters = deadLetters;
        this.payments = payments;
    }

    @PostMapping("/events")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void publish(@RequestBody OrderEvent event) {
        publisher.publish(event);
    }

    @GetMapping("/orders/{orderId}/steps")
    public List<String> steps(@PathVariable String orderId) {
        return steps.done(orderId);
    }

    @GetMapping("/dead-letters/count")
    public int deadLetterCount() {
        return deadLetters.count();
    }

    @PostMapping("/dead-letters/redrive")
    public Map<String, Integer> redrive() {
        return Map.of("moved", deadLetters.redrive());
    }

    @PutMapping("/demo/payment-outage")
    public void paymentOutage(@RequestParam boolean active) {
        payments.setDown(active);
    }
}
