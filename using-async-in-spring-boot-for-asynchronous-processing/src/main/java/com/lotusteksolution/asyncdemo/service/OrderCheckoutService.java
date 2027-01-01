package com.lotusteksolution.asyncdemo.service;

import java.util.concurrent.CompletableFuture;
import org.springframework.stereotype.Service;

@Service
public class OrderCheckoutService {

    private final OrderLookupService lookupService;
    private final NotificationService notificationService;

    public OrderCheckoutService(
            OrderLookupService lookupService,
            NotificationService notificationService) {
        this.lookupService = lookupService;
        this.notificationService = notificationService;
    }

    public OrderSummary checkout(String orderId) {
        CompletableFuture<String> inventoryFuture = lookupService.checkInventory(orderId);
        CompletableFuture<String> shippingFuture = lookupService.fetchShippingQuote(orderId);
        CompletableFuture<String> reportThreadFuture = lookupService.generateInvoiceThreadName(orderId);

        CompletableFuture.allOf(inventoryFuture, shippingFuture, reportThreadFuture).join();

        notificationService.sendReceipt(orderId);

        return new OrderSummary(
                orderId,
                inventoryFuture.join(),
                shippingFuture.join(),
                reportThreadFuture.join());
    }

    public String fetchRiskScoreWithFallback(String orderId) {
        return lookupService.fetchRiskScore(orderId)
                .exceptionally(ex -> "MANUAL_REVIEW")
                .join();
    }
}
