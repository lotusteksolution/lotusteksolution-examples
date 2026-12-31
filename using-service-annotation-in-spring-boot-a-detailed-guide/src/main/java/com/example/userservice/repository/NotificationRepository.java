package com.example.userservice.repository;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class NotificationRepository {

    private final JdbcClient jdbc;

    public NotificationRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(long userId, String message) {
        jdbc.sql("INSERT INTO notifications (user_id, message) VALUES (:userId, :message)")
                .param("userId", userId)
                .param("message", message)
                .update();
    }

    public int countFor(long userId) {
        return jdbc.sql("SELECT COUNT(*) FROM notifications WHERE user_id = :userId")
                .param("userId", userId)
                .query(Integer.class)
                .single();
    }
}
