package com.lotusteksolution.asyncdemo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationAuditLog auditLog;

    public NotificationService(NotificationAuditLog auditLog) {
        this.auditLog = auditLog;
    }

    @Async
    public void sendReceipt(String orderId) {
        String threadName = Thread.currentThread().getName();
        String requestId = MDC.get("requestId");
        log.info("Sending receipt for order {} on thread {}", orderId, threadName);
        auditLog.record(new NotificationResult(orderId, threadName, requestId));
    }

    @Async
    public void sendReceiptThatFails(String orderId) {
        throw new IllegalStateException("SMTP gateway unavailable for order " + orderId);
    }

    public void sendReceiptViaSelfCall(String orderId) {
        // Calling through "this" skips the Spring proxy and runs synchronously
        this.sendReceipt(orderId);
    }
}
