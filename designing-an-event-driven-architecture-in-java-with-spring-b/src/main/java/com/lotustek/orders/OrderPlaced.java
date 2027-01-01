package com.lotustek.orders;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

// Lives in the order service only
public record OrderPlaced(
        UUID eventId,          // lets consumers spot duplicates
        String type,           // "OrderPlaced"
        Instant occurredAt,
        UUID orderId,
        String customerEmail,
        BigDecimal total       // never double for money
) {}
