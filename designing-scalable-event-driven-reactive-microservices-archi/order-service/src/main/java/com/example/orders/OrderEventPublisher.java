package com.example.orders;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Component
public class OrderEventPublisher {

    static final String TOPIC = "orders";

    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;

    public OrderEventPublisher(KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /** Completes only after Kafka has confirmed the write, and fails if it did not. */
    public Mono<Void> publish(OrderCreatedEvent event) {
        return Mono.fromFuture(() -> kafkaTemplate.send(TOPIC, event.orderId(), event))
                .subscribeOn(Schedulers.boundedElastic()) // send() can block, keep it off the event loop
                .onErrorMap(ex -> new EventNotPublishedException(event.orderId(), ex))
                .then();
    }
}
