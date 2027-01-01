package com.example.broken;

import com.example.orders.OrderNotFoundException;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Throws the exception the way a cache or an async call often does: wrapped in another one. */
@RestController
class WrappingController {

    @GetMapping("/api/wrapped")
    String wrapped() {
        throw new IllegalStateException("Loading failed", new OrderNotFoundException(999));
    }
}
