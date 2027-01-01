package com.lotustek.orders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.kafka.test.context.EmbeddedKafka;

@SpringBootTest
@EmbeddedKafka(partitions = 6, topics = {"order-events", "order-events-dlt"})
class OutboxRelayOrderingTest {

    @Autowired OrderService orderService;
    @Autowired JdbcClient jdbc;

    @BeforeEach
    void clean() {
        TestAdvisoryLock.setGrantLock(true);
        jdbc.sql("delete from outbox").update();
        jdbc.sql("delete from orders").update();
    }

    @Test
    @SuppressWarnings("unchecked")
    void relayStopsAfterFailedRowSoLaterRowCannotJumpAhead() {
        orderService.place("first@example.com", new BigDecimal("10.00"));
        orderService.place("second@example.com", new BigDecimal("20.00"));

        KafkaTemplate<String, String> failingKafka = mock(KafkaTemplate.class);
        CompletableFuture<SendResult<String, String>> failed = new CompletableFuture<>();
        failed.completeExceptionally(new KafkaException("broker unreachable"));
        when(failingKafka.send(anyString(), anyString(), anyString())).thenReturn(failed);

        var relay = new OutboxRelay(jdbc, failingKafka);
        relay.publishPending();

        // Stopped on the first row instead of sending the second out of order
        verify(failingKafka, times(1)).send(anyString(), anyString(), anyString());

        long stillPending = jdbc.sql("select count(*) from outbox where published_at is null")
                .query(Long.class).single();
        assertThat(stillPending).isEqualTo(2);
    }
}
