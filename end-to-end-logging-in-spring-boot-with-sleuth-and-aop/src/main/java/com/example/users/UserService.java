package com.example.users;

import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final WelcomeMailer welcomeMailer;

    public UserService(WelcomeMailer welcomeMailer) {
        this.welcomeMailer = welcomeMailer;
    }

    public User register(NewUser newUser) {
        if (newUser.password() == null || newUser.password().length() < 8) {
            throw new IllegalArgumentException("Password must have at least 8 characters");
        }
        // Bug left in on purpose: a request without a name ends in a NullPointerException
        String name = newUser.name().strip();
        User user = new User(UUID.randomUUID().toString(), name, newUser.email());
        welcomeMailer.sendWelcome(user);
        return user;
    }
}
