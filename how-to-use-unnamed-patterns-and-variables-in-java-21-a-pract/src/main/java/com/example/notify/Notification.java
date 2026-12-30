package com.example.notify;

import java.util.Map;

public sealed interface Notification {

    record Email(String sender, String subject, String body) implements Notification {}

    record Sms(String sender, String message) implements Notification {}

    record Push(String deviceId, String title, String body, Map<String, Object> metadata)
            implements Notification {}
}
