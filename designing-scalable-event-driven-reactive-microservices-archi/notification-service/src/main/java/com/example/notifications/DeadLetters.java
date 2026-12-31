package com.example.notifications;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.Exceptions;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.util.retry.Retry;

@Component
public class DeadLetters {

    static final String TOPIC = "orders-notification-dlt";

    private final KafkaTemplate<String, String> kafkaTemplate;

    public DeadLetters(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /** Keeps trying until Kafka has the record, so the original is never committed too early. */
    public Mono<Void> publish(ConsumerRecord<String, String> record, Throwable error) {
        Throwable cause = Exceptions.isRetryExhausted(error) ? error.getCause() : error;
        var dead = new ProducerRecord<>(TOPIC, record.key(), record.value());
        dead.headers().add("error", cause.toString().getBytes(StandardCharsets.UTF_8));

        return Mono.fromFuture(() -> kafkaTemplate.send(dead))
                .subscribeOn(Schedulers.boundedElastic())
                .retryWhen(Retry.backoff(Long.MAX_VALUE, Duration.ofSeconds(1))
                        .maxBackoff(Duration.ofSeconds(30)))
                .then();
    }
}
