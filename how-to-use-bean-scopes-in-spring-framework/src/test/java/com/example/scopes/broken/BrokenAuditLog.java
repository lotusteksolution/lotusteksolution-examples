package com.example.scopes.broken;

import java.util.concurrent.CompletableFuture;

import com.example.scopes.RequestInfo;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class BrokenAuditLog {

    private final RequestInfo requestInfo;

    public BrokenAuditLog(RequestInfo requestInfo) {
        this.requestInfo = requestInfo;
    }

    @Async
    public CompletableFuture<String> record(int total) {
        // runs on another thread, where no request is active
        return CompletableFuture.completedFuture("request " + requestInfo.id() + " paid " + total);
    }
}
