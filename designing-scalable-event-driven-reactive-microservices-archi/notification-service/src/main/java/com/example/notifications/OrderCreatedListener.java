package com.example.notifications;

import java.time.Duration;
import java.util.Objects;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;
import tools.jackson.databind.json.JsonMapper;

@Component
public class OrderCreatedListener {

    private final JsonMapper jsonMapper;
    private final SentEmails sentEmails;
    private final EmailSender emailSender;
    private final DeadLetters deadLetters;

    public OrderCreatedListener(JsonMapper jsonMapper, SentEmails sentEmails,
                                EmailSender emailSender, DeadLetters deadLetters) {
        this.jsonMapper = jsonMapper;
        this.sentEmails = sentEmails;
        this.emailSender = emailSender;
        this.deadLetters = deadLetters;
    }

    @KafkaListener(topics = "orders")
    public Mono<Void> onOrderCreated(ConsumerRecord<String, String> record) {
        return Mono.fromCallable(() -> parse(record.value()))
                .flatMap(event -> sendOnce(event)
                        .retryWhen(Retry.backoff(2, Duration.ofSeconds(1))))
                .onErrorResume(ex -> deadLetters.publish(record, ex));
    }

    private Mono<Void> sendOnce(OrderCreatedEvent event) {
        return sentEmails.contains(event.orderId())
                .flatMap(alreadySent -> alreadySent ? Mono.empty() : sendAndRemember(event));
    }

    private Mono<Void> sendAndRemember(OrderCreatedEvent event) {
        return emailSender.sendOrderConfirmation(event)
                .timeout(Duration.ofSeconds(10))
                .then(sentEmails.add(event.orderId()));
    }

    private OrderCreatedEvent parse(String json) {
        return Objects.requireNonNull(jsonMapper.readValue(json, OrderCreatedEvent.class), "empty event");
    }
}
