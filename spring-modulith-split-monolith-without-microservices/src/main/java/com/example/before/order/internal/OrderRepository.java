package com.example.before.order.internal;

import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class OrderRepository {

    private final JdbcClient jdbc;

    public OrderRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void save(UUID id, String sku, int quantity, String email) {
        jdbc.sql("insert into orders (id, sku, quantity, email) values (?, ?, ?, ?)")
                .params(id, sku, quantity, email)
                .update();
    }

    public String findEmail(UUID id) {
        return jdbc.sql("select email from orders where id = ?")
                .param(id)
                .query(String.class)
                .single();
    }
}
