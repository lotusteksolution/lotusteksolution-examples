package com.example.notifications;

import java.time.Duration;
import java.util.UUID;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest(properties = "spring.kafka.consumer.max-poll-records=5")
@EmbeddedKafka(topics = {"orders", DeadLetters.TOPIC}, partitions = 1,
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class OrderCreatedListenerTest {

    @TestConfiguration
    static class Config {
        @Bean
        @Primary
        FakeEmailSender fakeEmailSender() {
            return new FakeEmailSender();
        }
    }

    @Autowired
    KafkaTemplate<String, String> kafka;

    @Autowired
    KafkaAdmin admin;

    @Autowired
    EmbeddedKafkaBroker broker;

    @Autowired
    FakeEmailSender emails;

    @Autowired
    SentEmails sentEmails;

    @Test
    void failedEmailIsRetriedUntilItIsSent() {
        String id = publish("flaky@example.com");

        await().atMost(Duration.ofSeconds(15)).until(() -> emails.sentFor(id) == 1);
        assertThat(emails.attemptsFor(id)).isEqualTo(2);
    }

    @Test
    void emailThatNeverWorksEndsUpInTheDeadLetterTopic() {
        String id = publish("down@example.com");

        ConsumerRecord<String, String> dead = awaitDeadLetter(id);

        assertThat(emails.attemptsFor(id)).isEqualTo(3); // first try + 2 retries
        assertThat(dead.value()).contains("down@example.com");
    }

    @Test
    void offsetIsCommittedOnlyAfterTheDeadLetterIsStored() throws Exception {
        String id = UUID.randomUUID().toString();
        long offset = kafka.send("orders", id, json(id, "down@example.com")).get()
                .getRecordMetadata().offset();

        await().atMost(Duration.ofSeconds(15)).until(() -> emails.attemptsFor(id) == 2);
        assertThat(CommittedOffsets.of(admin, "notification-service", "orders"))
                .isLessThanOrEqualTo(offset); // still retrying: a crash now replays the record

        awaitDeadLetter(id);
        await().atMost(Duration.ofSeconds(15))
                .until(() -> CommittedOffsets.of(admin, "notification-service", "orders") > offset);
    }

    @Test
    void unreadableMessageGoesToTheDeadLetterTopicAndDoesNotBlockTheNextOne() {
        String badKey = UUID.randomUUID().toString();
        kafka.send("orders", badKey, "this is not JSON");
        String id = publish("ann@example.com");

        await().atMost(Duration.ofSeconds(15)).until(() -> emails.sentFor(id) == 1);
        assertThat(awaitDeadLetter(badKey).value()).isEqualTo("this is not JSON");
    }

    @Test
    void sameEventTwiceSendsOneEmail() {
        String id = publish("ann@example.com");
        await().atMost(Duration.ofSeconds(15)).until(() -> sentEmails.contains(id).block());

        kafka.send("orders", id, json(id, "ann@example.com")); // Kafka redelivers it
        String next = publish("bob@example.com");              // same partition, so it comes after

        await().atMost(Duration.ofSeconds(15)).until(() -> sentEmails.contains(next).block());
        assertThat(emails.sentFor(id)).isEqualTo(1);
    }

    @Test
    void slowEmailsOverlapButNeverExceedMaxPollRecords() {
        int before = emails.sent.size();
        for (int i = 0; i < 20; i++) {
            publish("slow@example.com");
        }

        await().atMost(Duration.ofSeconds(20)).until(() -> emails.sent.size() >= before + 20);
        assertThat(emails.maxInFlight.get()).isBetween(2, 5);
    }

    private String publish(String email) {
        String id = UUID.randomUUID().toString();
        kafka.send("orders", id, json(id, email));
        return id;
    }

    private static String json(String id, String email) {
        return """
                {"orderId": "%s", "customerEmail": "%s", "totalAmount": 49.90}
                """.formatted(id, email);
    }

    private ConsumerRecord<String, String> awaitDeadLetter(String key) {
        var props = KafkaTestUtils.consumerProps(broker, UUID.randomUUID().toString(), true);
        try (Consumer<String, String> consumer = new DefaultKafkaConsumerFactory<>(
                props, new StringDeserializer(), new StringDeserializer()).createConsumer()) {
            broker.consumeFromAnEmbeddedTopic(consumer, DeadLetters.TOPIC);
            long deadline = System.nanoTime() + Duration.ofSeconds(15).toNanos();
            while (System.nanoTime() < deadline) {
                for (var record : consumer.poll(Duration.ofMillis(200))) {
                    if (key.equals(record.key())) {
                        return record;
                    }
                }
            }
        }
        throw new AssertionError("No dead letter for key " + key);
    }
}
