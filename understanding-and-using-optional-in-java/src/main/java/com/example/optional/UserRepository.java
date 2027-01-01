package com.example.optional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** In-memory stand-in for a database table without a unique index on email. */
public class UserRepository {

    private final List<User> rows = new ArrayList<>();

    public User insert(String email, String nickname) {
        User user = new User(rows.size() + 1, email, nickname);
        rows.add(user);
        return user;
    }

    public Optional<User> findByEmail(String email) {
        return rows.stream()
                .filter(user -> user.email().equals(email))
                .findFirst();
    }

    public int count() {
        return rows.size();
    }
}
