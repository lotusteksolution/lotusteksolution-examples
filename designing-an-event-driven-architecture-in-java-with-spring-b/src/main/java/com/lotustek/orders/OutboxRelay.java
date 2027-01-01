package com.lotustek.orders;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxRelay {
    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);

    record Row(long id, String topic, String messageKey, String payload) {}

    private final JdbcClient jdbc;
    private final KafkaTemplate<String, String> kafka;

    public OutboxRelay(JdbcClient jdbc, KafkaTemplate<String, String> kafka) {
        this.jdbc = jdbc;
        this.kafka = kafka;
    }

    @Scheduled(fixedDelay = 500)
    @Transactional
    public void publishPending() {
        // Only one app instance relays at a time; released when the transaction ends
        boolean myTurn = jdbc.sql("select pg_try_advisory_xact_lock(4217)")
                .query(Boolean.class).single();
        if (!myTurn) return;

        List<Row> rows = jdbc.sql("""
                select id, topic, message_key, payload from outbox
                where published_at is null order by id limit 100""")
            .query(Row.class).list();

        for (Row row : rows) {
            try {
                // Wait for Kafka to confirm before touching the next row
                kafka.send(row.topic(), row.messageKey(), row.payload())
                     .get(10, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (ExecutionException | TimeoutException | KafkaException e) {
                log.warn("Outbox row {} not sent, will retry", row.id(), e);
                return; // stop here: sending later rows would break the order
            }
            jdbc.sql("update outbox set published_at = now() where id = :id")
                .param("id", row.id()).update();
        }
    }
}
