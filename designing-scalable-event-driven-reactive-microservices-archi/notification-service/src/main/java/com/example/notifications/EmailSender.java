package com.example.notifications;

import reactor.core.publisher.Mono;

public interface EmailSender {

    Mono<Void> sendOrderConfirmation(OrderCreatedEvent event);
}
