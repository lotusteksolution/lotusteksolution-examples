package com.example.orders;

import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class OrderSteps {

    private final JdbcClient jdbc;

    public OrderSteps(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public int lastSequence(String orderId) {
        return jdbc.sql("select coalesce(max(sequence), 0) from order_step where order_id = ?")
                .param(orderId)
                .query(Integer.class)
                .single();
    }

    public void save(OrderEvent event) {
        jdbc.sql("insert into order_step (order_id, sequence, type) values (?, ?, ?)")
                .params(event.orderId(), event.sequence(), event.type().name())
                .update();
    }

    public List<String> done(String orderId) {
        return jdbc.sql("select type from order_step where order_id = ? order by sequence")
                .param(orderId)
                .query(String.class)
                .list();
    }
}
