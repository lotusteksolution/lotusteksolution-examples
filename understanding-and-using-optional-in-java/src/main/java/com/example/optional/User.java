package com.example.optional;

import java.util.Optional;

/** The nickname column is nullable: many users never set one. */
public record User(int id, String email, String nickname) {

    public Optional<String> nicknameIfSet() {
        return Optional.ofNullable(nickname);
    }
}
