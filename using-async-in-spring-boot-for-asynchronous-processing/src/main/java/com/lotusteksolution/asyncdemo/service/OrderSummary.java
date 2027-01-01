package com.lotusteksolution.asyncdemo.service;

public record OrderSummary(
        String orderId,
        String inventoryStatus,
        String shippingQuote,
        String reportThread) {
}
