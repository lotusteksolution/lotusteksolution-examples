package com.example.wallet;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxPublisher {

    public record Event(long id, String payload) {
    }

    private final JdbcClient jdbc;
    private final MessageSender sender;

    public OutboxPublisher(JdbcClient jdbc, MessageSender sender) {
        this.jdbc = jdbc;
        this.sender = sender;
    }

    // Runs in every container on purpose: SKIP LOCKED hands each one different rows
    @Scheduled(initialDelayString = "${outbox.initial-delay}", fixedDelayString = "${outbox.poll-delay}")
    @Transactional
    public void publishBatch() {
        List<Event> events = jdbc.sql("""
                SELECT id, payload FROM outbox
                WHERE sent_at IS NULL
                ORDER BY id
                LIMIT 10
                FOR UPDATE SKIP LOCKED
                """)
                .query(Event.class).list();

        for (Event event : events) {
            sender.send(event.id(), event.payload());
            jdbc.sql("UPDATE outbox SET sent_at = now() WHERE id = :id")
                    .param("id", event.id())
                    .update();
        }
    }
}
