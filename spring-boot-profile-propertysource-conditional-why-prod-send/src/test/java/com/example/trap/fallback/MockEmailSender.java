package com.example.trap.fallback;

import com.example.configdemo.email.EmailSender;

public class MockEmailSender implements EmailSender {

    @Override
    public void send(String to, String subject, String body) {
        System.out.println("Mock email to " + to);
    }
}
