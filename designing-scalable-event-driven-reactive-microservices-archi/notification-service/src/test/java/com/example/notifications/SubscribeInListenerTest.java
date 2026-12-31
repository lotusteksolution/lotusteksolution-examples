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
import org.springframework.kafka.support.converter.RecordMessageConverter;
import org.springframework.kafka.support.converter.StringJacksonJsonMessageConverter;
import org.springframework.kafka.test.context.EmbeddedKafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/** This test passes because the bug is real: do not copy the listener. */
@SpringBootTest
@EmbeddedKafka(topics = {"orders", "orders-subscribe"}, partitions = 1,
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class SubscribeInListenerTest {

    static class BrokenListener {

        final FakeEmailSender emails = new FakeEmailSender();

        @KafkaListener(topics = "orders-subscribe", groupId = "subscribe")
        void onOrderCreated(OrderCreatedEvent event) {
            emails.sendOrderConfirmation(event).subscribe(); // returns before the email is sent
        }
    }

    @TestConfiguration
    static class Config {
        @Bean
        BrokenListener brokenListener() {
            return new BrokenListener();
        }

        @Bean
        RecordMessageConverter jsonConverter() {
            return new StringJacksonJsonMessageConverter();
        }
    }

    @Autowired
    KafkaTemplate<String, String> kafka;

    @Autowired
    KafkaAdmin admin;

    @Autowired
    BrokenListener broken;

    @Test
    void offsetIsCommittedAndTheFailedEmailIsNeverRetried() throws Exception {
        String id = UUID.randomUUID().toString();
        kafka.send("orders-subscribe", id, """
                {"orderId": "%s", "customerEmail": "flaky@example.com"}
                """.formatted(id));

        await().atMost(Duration.ofSeconds(15))
                .until(() -> CommittedOffsets.of(admin, "subscribe", "orders-subscribe") == 1);
        Thread.sleep(3000); // the default error handler retries at once, so a retry would show by now

        assertThat(broken.emails.attemptsFor(id)).isEqualTo(1);
        assertThat(broken.emails.sentFor(id)).isZero(); // one retry would have sent it
    }
}
