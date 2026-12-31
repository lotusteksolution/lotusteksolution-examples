package com.example.userservice.repository;

import com.example.userservice.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {

    private final JdbcClient jdbc;

    public UserRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public User insert(String name, String email) {
        var key = new GeneratedKeyHolder();
        jdbc.sql("INSERT INTO users (name, email) VALUES (:name, :email)")
                .param("name", name)
                .param("email", email)
                .update(key, "id");
        return new User(key.getKey().longValue(), name, email);
    }

    public Optional<User> findById(long id) {
        return jdbc.sql("SELECT id, name, email FROM users WHERE id = :id")
                .param("id", id)
                .query(User.class)
                .optional();
    }

    public List<User> findAll() {
        return jdbc.sql("SELECT id, name, email FROM users ORDER BY id")
                .query(User.class)
                .list();
    }

    public boolean existsByEmail(String email) {
        return jdbc.sql("SELECT COUNT(*) FROM users WHERE email = :email")
                .param("email", email)
                .query(Integer.class)
                .single() > 0;
    }
}
