package com.example.orders;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class EventNotPublishedException extends RuntimeException {

    public EventNotPublishedException(String orderId, Throwable cause) {
        super("Kafka did not confirm the event for order " + orderId, cause);
    }
}
