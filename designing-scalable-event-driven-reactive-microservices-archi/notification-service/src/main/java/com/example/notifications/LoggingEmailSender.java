package com.example.notifications;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/** Stand-in for a real provider, which you would call with WebClient. */
@Component
class LoggingEmailSender implements EmailSender {

    private static final Logger log = LoggerFactory.getLogger(LoggingEmailSender.class);

    @Override
    public Mono<Void> sendOrderConfirmation(OrderCreatedEvent event) {
        return Mono.fromRunnable(() ->
                log.info("Confirmation for order {} sent to {}", event.orderId(), event.customerEmail()));
    }
}
