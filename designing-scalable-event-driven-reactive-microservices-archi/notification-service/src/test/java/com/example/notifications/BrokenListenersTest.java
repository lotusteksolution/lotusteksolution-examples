package com.example.notifications;

import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.converter.RecordMessageConverter;
import org.springframework.kafka.support.converter.StringJacksonJsonMessageConverter;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.util.backoff.FixedBackOff;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/** These tests pass because the bugs are real: do not copy the listeners. */
@SpringBootTest
@EmbeddedKafka(topics = {"orders", "failing-email", "bad-json"}, partitions = 1,
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class BrokenListenersTest {

    static class BrokenListeners {

        final FakeEmailSender emails = new FakeEmailSender();

        @KafkaListener(topics = "failing-email", groupId = "failing-email")
        Mono<Void> leavesRetriesToTheContainer(OrderCreatedEvent event) {
            return emails.sendOrderConfirmation(event);
        }

        @KafkaListener(topics = "bad-json", groupId = "bad-json")
        Mono<Void> leavesParsingToTheContainer(OrderCreatedEvent event) {
            return emails.sendOrderConfirmation(event);
        }
    }

    @TestConfiguration
    static class Config {
        @Bean
        BrokenListeners brokenListeners() {
            return new BrokenListeners();
        }

        @Bean
        RecordMessageConverter jsonConverter() {
            return new StringJacksonJsonMessageConverter();
        }

        @Bean
        DefaultErrorHandler errorHandler() {
            return new DefaultErrorHandler(new FixedBackOff(10_000, 2)); // long, so we can look inside it
        }
    }

    @Autowired
    KafkaTemplate<String, String> kafka;

    @Autowired
    KafkaAdmin admin;

    @Autowired
    BrokenListeners broken;

    @Test
    void failedMonoIsCommittedBeforeItsRetry() {
        String id = publish("failing-email", "down@example.com");

        await().atMost(Duration.ofSeconds(8))
                .until(() -> CommittedOffsets.of(admin, "failing-email", "failing-email") == 1);

        // The first retry is still to come, but a crash now would skip this record.
        assertThat(broken.emails.attemptsFor(id)).isEqualTo(1);
    }

    @Test
    void oneUnreadableMessageStopsThePartition() throws Exception {
        String first = publish("bad-json", "ann@example.com");
        await().atMost(Duration.ofSeconds(8)).until(() -> broken.emails.sentFor(first) == 1);

        kafka.send("bad-json", "bad", "this is not JSON");
        String next = publish("bad-json", "bob@example.com");
        Thread.sleep(15_000); // longer than the back-off

        assertThat(broken.emails.attemptsFor(next)).isZero();
    }

    private String publish(String topic, String email) {
        String id = UUID.randomUUID().toString();
        kafka.send(topic, id, """
                {"orderId": "%s", "customerEmail": "%s"}
                """.formatted(id, email));
        return id;
    }
}
