package com.example.shop.order;

import java.util.UUID;

public record OrderPlaced(UUID orderId, String email) {
}
