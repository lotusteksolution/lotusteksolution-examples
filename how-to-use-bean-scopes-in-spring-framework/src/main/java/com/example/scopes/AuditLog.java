package com.example.scopes;

import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AuditLog {

    private static final Logger log = LoggerFactory.getLogger(AuditLog.class);

    @Async
    public CompletableFuture<String> record(String requestId, int total) {
        String line = "request " + requestId + " paid " + total;
        log.info(line);
        return CompletableFuture.completedFuture(line);
    }
}
