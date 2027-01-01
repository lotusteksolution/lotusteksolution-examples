package com.lotusteksolution.asyncdemo.service;

import java.time.Duration;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Component;

@Component
public class NotificationAuditLog {

    private final BlockingQueue<NotificationResult> deliveries = new LinkedBlockingQueue<>();

    public void record(NotificationResult result) {
        deliveries.offer(result);
    }

    public NotificationResult awaitNext(Duration timeout) throws InterruptedException {
        return deliveries.poll(timeout.toMillis(), TimeUnit.MILLISECONDS);
    }

    public void clear() {
        deliveries.clear();
    }
}
