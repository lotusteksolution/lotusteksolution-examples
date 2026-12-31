package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import java.util.UUID;

import com.example.shop.notification.EmailSender;
import com.example.shop.order.OrderPlaced;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = {
        "spring.modulith.events.staleness.published=1s",
        "spring.modulith.events.staleness.check-interval=200ms"
})
class StuckEventTests {

    @Autowired ApplicationEventPublisher events;
    @Autowired FailedEventRetry retry;
    @Autowired JdbcClient jdbc;
    @MockitoBean EmailSender email;

    @Test
    void theStalenessCheckMakesAStuckEventRetryable() {
        // No transaction, so the listener never starts: the same row a crash would leave behind.
        events.publishEvent(new OrderPlaced(UUID.randomUUID(), "bob@example.com"));

        await().untilAsserted(() -> assertThat(
                jdbc.sql("select status from event_publication").query(String.class).single())
                .isEqualTo("FAILED"));
        retry.retry();

        verify(email, timeout(5000)).send(eq("bob@example.com"), any());
    }
}
