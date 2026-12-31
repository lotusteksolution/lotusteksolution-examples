package com.example.userservice.service;

public class EmailTakenException extends RuntimeException {

    public EmailTakenException(String email) {
        super("Email already registered: " + email);
    }
}
