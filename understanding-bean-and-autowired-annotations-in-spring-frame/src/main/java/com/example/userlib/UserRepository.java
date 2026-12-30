package com.example.userlib;

import java.util.List;

/** Plays the part of a class from a library: no Spring annotations, and you can't add any. */
public class UserRepository {

    private final List<String> users;

    public UserRepository(String... users) {
        this.users = List.of(users);
    }

    public List<String> findAll() {
        return users;
    }
}
