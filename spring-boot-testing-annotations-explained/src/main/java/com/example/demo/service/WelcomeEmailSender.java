package com.example.demo.service;

import org.springframework.stereotype.Component;

@Component
public class WelcomeEmailSender {

    public void sendTo(String name) {
        // A real app calls its mail provider here. A test must never get this far.
        throw new IllegalStateException("No mail server configured, cannot greet " + name);
    }
}
