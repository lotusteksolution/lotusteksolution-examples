package com.example.optional;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(String email) {
        super("No user with email " + email);
    }
}
