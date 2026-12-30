package com.example.trap.fallback;

import com.example.configdemo.email.EmailSender;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
public class RealEmailSender implements EmailSender {

    @Override
    public void send(String to, String subject, String body) {
        System.out.println("Sending real email to " + to);
    }
}
