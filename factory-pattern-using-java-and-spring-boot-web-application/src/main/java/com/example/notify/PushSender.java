package com.example.notify;

import org.springframework.stereotype.Component;

@Component
public class PushSender implements NotificationSender {

    @Override
    public Channel channel() {
        return Channel.PUSH;
    }

    @Override
    public Receipt send(NotificationRequest request) {
        // Call your push service here.
        return new Receipt(channel(), "Push to device " + request.to());
    }
}
