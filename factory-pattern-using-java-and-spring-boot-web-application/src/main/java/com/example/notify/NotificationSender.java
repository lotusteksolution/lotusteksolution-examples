package com.example.notify;

public interface NotificationSender {

    Channel channel();

    Receipt send(NotificationRequest request);
}
