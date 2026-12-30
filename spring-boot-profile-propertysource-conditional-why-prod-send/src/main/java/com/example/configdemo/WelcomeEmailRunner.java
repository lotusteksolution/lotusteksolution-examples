package com.example.configdemo;

import com.example.configdemo.email.EmailSender;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class WelcomeEmailRunner implements ApplicationRunner {

    private final EmailSender emailSender;

    public WelcomeEmailRunner(EmailSender emailSender) {
        this.emailSender = emailSender;
    }

    @Override
    public void run(ApplicationArguments args) {
        emailSender.send("user@example.com", "Welcome", "Hello from Config Demo!");
    }
}
