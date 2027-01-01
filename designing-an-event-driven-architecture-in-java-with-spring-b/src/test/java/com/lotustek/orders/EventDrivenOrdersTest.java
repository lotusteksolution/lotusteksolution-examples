package com.lotustek.orders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
@EmbeddedKafka(
        partitions = 6,
        topics = {"order-events", "order-events-dlt"})
class EventDrivenOrdersTest {

    @Autowired OrderService orderService;
    @Autowired OutboxRelay outboxRelay;
    @Autowired JdbcClient jdbc;
    @Autowired TransactionTemplate tx;
    @Autowired KafkaTemplate<String, String> kafka;
    @Autowired EmbeddedKafkaBroker broker;

    @BeforeEach
    void resetDatabase() {
        TestAdvisoryLock.setGrantLock(true);
        jdbc.sql("delete from email_job").update();
        jdbc.sql("delete from processed_event").update();
        jdbc.sql("delete from outbox").update();
        jdbc.sql("delete from orders").update();
    }

    @Test
    void rolledBackTransactionProducesNoGhostOrderOrOutboxEvent() {
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            orderService.place("ghost@example.com", new BigDecimal("49.99"));
            throw new IllegalStateException("payment check failed after insert");
        })).isInstanceOf(IllegalStateException.class);

        long orderCount = jdbc.sql("select count(*) from orders").query(Long.class).single();
        long outboxCount = jdbc.sql("select count(*) from outbox").query(Long.class).single();

        assertThat(orderCount).isZero();
        assertThat(outboxCount).isZero();
    }

    @Test
    void orderFlowsThroughOutboxRelayToNotificationConsumer() {
        UUID orderId = orderService.place("alice@example.com", new BigDecimal("79.50"));

        outboxRelay.publishPending();

        awaitUntil(() -> countEmailJobs(orderId) == 1);

        long pending = jdbc.sql("select count(*) from outbox where published_at is null")
                .query(Long.class).single();
        String recipient = jdbc.sql("select recipient from email_job where order_id = :id")
                .param("id", orderId)
                .query(String.class).single();

        assertThat(pending).isZero();
        assertThat(recipient).isEqualTo("alice@example.com");
    }

    @Test
    void relaySkipsBatchWhenAnotherInstanceHoldsAdvisoryLock() {
        TestAdvisoryLock.setGrantLock(false);
        orderService.place("locked@example.com", new BigDecimal("19.00"));

        outboxRelay.publishPending();

        long pending = jdbc.sql("select count(*) from outbox where published_at is null")
                .query(Long.class).single();
        assertThat(pending).isEqualTo(1);
    }

    @Test
    void duplicateEventIsIgnoredByIdempotentConsumer() throws Exception {
        UUID eventId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        String payload = """
                {"eventId":"%s","type":"OrderPlaced","occurredAt":"2027-01-01T12:00:00Z",
                 "orderId":"%s","customerEmail":"bob@example.com","total":120.00}
                """.formatted(eventId, orderId);

        // Simulate a relay crash that published the same event twice
        kafka.send("order-events", orderId.toString(), payload).get();
        kafka.send("order-events", orderId.toString(), payload).get();

        awaitUntil(() -> countEmailJobs(orderId) == 1);
        Thread.sleep(300);

        assertThat(countEmailJobs(orderId)).isEqualTo(1);
    }

    @Test
    void nonOrderPlacedEventOnSameTopicIsIgnored() throws Exception {
        UUID orderId = UUID.randomUUID();
        String cancelled = """
                {"eventId":"%s","type":"OrderCancelled","orderId":"%s"}
                """.formatted(UUID.randomUUID(), orderId);

        kafka.send("order-events", orderId.toString(), cancelled).get();
        // Send a real OrderPlaced afterward on the same key to prove the consumer moved past OrderCancelled
        UUID followUpOrder = orderService.place("after@example.com", new BigDecimal("15.00"));
        outboxRelay.publishPending();

        awaitUntil(() -> countEmailJobs(followUpOrder) == 1);
        assertThat(countEmailJobs(orderId)).isZero();
    }

    @Test
    void poisonJsonRoutesToDeadLetterTopic() throws Exception {
        String key = UUID.randomUUID().toString();
        kafka.send("order-events", key, "{not-valid-json").get();

        Map<String, Object> props = KafkaTestUtils.consumerProps(broker, "dlt-verifier", true);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        try (Consumer<String, String> consumer = new DefaultKafkaConsumerFactory<>(
                props, new StringDeserializer(), new StringDeserializer()).createConsumer()) {
            broker.consumeFromAnEmbeddedTopic(consumer, "order-events-dlt");
            ConsumerRecords<String, String> records = KafkaTestUtils.getRecords(consumer, Duration.ofSeconds(10));
            assertThat(records.count()).isGreaterThanOrEqualTo(1);
            boolean matched = false;
            for (var rec : records) {
                if (key.equals(rec.key()) && "{not-valid-json".equals(rec.value())) {
                    matched = true;
                }
            }
            assertThat(matched).isTrue();
        }
    }

    private long countEmailJobs(UUID orderId) {
        return jdbc.sql("select count(*) from email_job where order_id = :id")
                .param("id", orderId)
                .query(Long.class).single();
    }

    private void awaitUntil(BooleanSupplier condition) {
        long deadline = System.currentTimeMillis() + 10_000;
        while (System.currentTimeMillis() < deadline) {
            if (condition.getAsBoolean()) return;
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new AssertionError("Interrupted while waiting", e);
            }
        }
        throw new AssertionError("Timed out waiting for condition");
    }
}
