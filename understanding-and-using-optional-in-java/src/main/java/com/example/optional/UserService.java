package com.example.optional;

import java.util.List;
import java.util.Optional;

public class UserService {

    private final UserRepository active;
    private final UserRepository archive;

    public UserService(UserRepository active, UserRepository archive) {
        this.active = active;
        this.archive = archive;
    }

    /** BUG: insert() runs on every call, even when the user was found. */
    public User getOrCreateBroken(String email) {
        return active.findByEmail(email)
                .orElse(active.insert(email, null));
    }

    /** The lambda runs only when the Optional is empty. */
    public User getOrCreate(String email) {
        return active.findByEmail(email)
                .orElseGet(() -> active.insert(email, null));
    }

    public User getRequired(String email) {
        return active.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));
    }

    public String displayName(String email) {
        return active.findByEmail(email)
                .flatMap(User::nicknameIfSet)
                .filter(nickname -> !nickname.isBlank())
                .map(String::trim)
                .orElse("Guest");
    }

    /** BUG: a real user without a nickname is reported as "No user with email ...". */
    public String nicknameBroken(String email) {
        return active.findByEmail(email)
                .map(User::nickname)
                .orElseThrow(() -> new UserNotFoundException(email));
    }

    /** Check the user first, then deal with the missing nickname separately. */
    public Optional<String> nickname(String email) {
        return getRequired(email).nicknameIfSet();
    }

    public Optional<User> findAnywhere(String email) {
        return active.findByEmail(email)
                .or(() -> archive.findByEmail(email));
    }

    public List<User> findAll(List<String> emails) {
        return emails.stream()
                .map(active::findByEmail)
                .flatMap(Optional::stream)
                .toList();
    }
}
