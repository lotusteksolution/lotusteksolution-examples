package com.example.configdemo.email;

public interface EmailSender {

    void send(String to, String subject, String body);
}
