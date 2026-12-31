package com.example.userservice.service;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(long id) {
        super("No user with id " + id);
    }
}
