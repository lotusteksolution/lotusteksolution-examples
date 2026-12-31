package com.example.notifications;

/** Only the fields this service needs. Unknown JSON fields are ignored. */
public record OrderCreatedEvent(String orderId, String customerEmail) {
}
