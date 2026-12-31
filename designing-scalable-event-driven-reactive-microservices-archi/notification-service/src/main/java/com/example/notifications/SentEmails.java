package com.example.notifications;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public class SentEmails {

    private final DatabaseClient db;

    public SentEmails(DatabaseClient db) {
        this.db = db;
    }

    public Mono<Boolean> contains(String orderId) {
        return db.sql("SELECT order_id FROM sent_email WHERE order_id = :id")
                .bind("id", orderId)
                .fetch().first()
                .hasElement();
    }

    public Mono<Void> add(String orderId) {
        return db.sql("INSERT INTO sent_email (order_id) VALUES (:id)")
                .bind("id", orderId)
                .then();
    }
}
