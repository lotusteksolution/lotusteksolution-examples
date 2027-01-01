package com.example.notify;

import org.springframework.stereotype.Component;

@Component
public class SmsSender implements NotificationSender {

    @Override
    public Channel channel() {
        return Channel.SMS;
    }

    @Override
    public Receipt send(NotificationRequest request) {
        // Call your SMS gateway here.
        return new Receipt(channel(), "SMS to " + request.to());
    }
}
