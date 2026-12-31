package com.example.orders;

import java.math.BigDecimal;

public record OrderCreatedEvent(String orderId, String customerEmail, BigDecimal totalAmount) {
}
