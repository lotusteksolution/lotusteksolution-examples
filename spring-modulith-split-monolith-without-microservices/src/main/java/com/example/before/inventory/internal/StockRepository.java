package com.example.before.inventory.internal;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class StockRepository {

    private final JdbcClient jdbc;

    public StockRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public boolean take(String sku, int quantity) {
        return jdbc.sql("update stock set available = available - ? where sku = ? and available >= ?")
                .params(quantity, sku, quantity)
                .update() == 1;
    }
}
