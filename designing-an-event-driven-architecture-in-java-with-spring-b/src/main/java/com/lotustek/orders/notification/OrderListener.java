package com.lotustek.orders.notification;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderListener {
    private final JdbcClient jdbc;

    public OrderListener(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @KafkaListener(topics = "order-events", groupId = "notification")
    @Transactional
    public void on(OrderMessage event) {
        if (!"OrderPlaced".equals(event.type())) return;

        // event_id is the primary key, so a duplicate inserts 0 rows
        int inserted = jdbc.sql("""
                insert into processed_event (event_id) values (:id)
                on conflict do nothing""")
            .param("id", event.eventId()).update();
        if (inserted == 0) return;

        jdbc.sql("insert into email_job (order_id, recipient) values (:order, :to)")
            .param("order", event.orderId())
            .param("to", event.customerEmail())
            .update();
    }
}
