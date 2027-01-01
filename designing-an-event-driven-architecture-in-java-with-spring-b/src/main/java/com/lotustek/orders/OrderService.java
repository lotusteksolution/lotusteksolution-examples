package com.lotustek.orders;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Service
public class OrderService {
    private final JdbcClient jdbc;
    private final JsonMapper json;

    public OrderService(JdbcClient jdbc, JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    // total is calculated on the server, never taken from the browser
    @Transactional
    public UUID place(String customerEmail, BigDecimal total) {
        UUID orderId = UUID.randomUUID();

        jdbc.sql("""
                insert into orders (id, customer_email, total, status)
                values (:id, :email, :total, 'PLACED')""")
            .param("id", orderId)
            .param("email", customerEmail)
            .param("total", total)
            .update();

        var event = new OrderPlaced(UUID.randomUUID(), "OrderPlaced",
                Instant.now(), orderId, customerEmail, total);

        jdbc.sql("""
                insert into outbox (topic, message_key, payload)
                values ('order-events', :key, :payload)""")
            .param("key", orderId.toString())
            .param("payload", json.writeValueAsString(event))
            .update();

        return orderId;
    }
}
