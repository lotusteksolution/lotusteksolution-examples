package com.lotustek.orders.notification;

import java.util.UUID;

// Lives in the notification service
public record OrderMessage(UUID eventId, String type, UUID orderId, String customerEmail) {}
