package com.example.notify;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class EmailSender implements NotificationSender {

    private final String from;

    public EmailSender(@Value("${notify.email.from}") String from) {
        this.from = from;
    }

    @Override
    public Channel channel() {
        return Channel.EMAIL;
    }

    @Override
    public Receipt send(NotificationRequest request) {
        // Call your mail provider here.
        return new Receipt(channel(), "Email from " + from + " to " + request.to());
    }
}
