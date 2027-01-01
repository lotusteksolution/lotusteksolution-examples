package com.lotusteksolution.asyncdemo.service;

import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class OrderLookupService {

    private static final Logger log = LoggerFactory.getLogger(OrderLookupService.class);

    @Async
    public CompletableFuture<String> checkInventory(String orderId) {
        pause(150);
        log.info("Checked inventory for {} on {}", orderId, Thread.currentThread().getName());
        return CompletableFuture.completedFuture("IN_STOCK:" + orderId);
    }

    @Async
    public CompletableFuture<String> fetchShippingQuote(String orderId) {
        pause(150);
        log.info("Fetched shipping quote for {} on {}", orderId, Thread.currentThread().getName());
        return CompletableFuture.completedFuture("EXPRESS_12.50");
    }

    @Async("reportExecutor")
    public CompletableFuture<String> generateInvoiceThreadName(String orderId) {
        pause(150);
        String threadName = Thread.currentThread().getName();
        log.info("Generated invoice for {} on {}", orderId, threadName);
        return CompletableFuture.completedFuture(threadName);
    }

    @Async
    public CompletableFuture<String> fetchRiskScore(String orderId) {
        if ("BLOCKED".equals(orderId)) {
            throw new IllegalArgumentException("Risk check rejected order " + orderId);
        }
        return CompletableFuture.completedFuture("LOW_RISK");
    }

    private void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while running async lookup", e);
        }
    }
}
