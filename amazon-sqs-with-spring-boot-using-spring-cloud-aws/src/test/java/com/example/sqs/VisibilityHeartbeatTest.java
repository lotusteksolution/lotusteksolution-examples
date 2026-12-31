package com.example.sqs;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

import io.awspring.cloud.sqs.listener.Visibility;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class VisibilityHeartbeatTest {

    private final AtomicInteger calls = new AtomicInteger();

    @Test
    void stopsWhenTheJobIsDone() throws Exception {
        var heartbeat = heartbeat(Duration.ofMinutes(1));
        try (var beat = heartbeat.start(countCalls())) {
            Thread.sleep(500);
        }
        int callsWhenDone = calls.get();

        Thread.sleep(300);

        assertThat(callsWhenDone).isPositive();
        assertThat(calls.get()).isEqualTo(callsWhenDone);
    }

    @Test
    void givesUpOnAHungJob() throws Exception {
        var heartbeat = heartbeat(Duration.ofMillis(300));
        try (var beat = heartbeat.start(countCalls())) {
            Thread.sleep(600);
            int callsAfterLimit = calls.get();

            Thread.sleep(300);

            assertThat(callsAfterLimit).isPositive();
            assertThat(calls.get()).isEqualTo(callsAfterLimit);
        }
    }

    @Test
    void keepsBeatingAfterOneFailedCall() throws Exception {
        Visibility failing = seconds -> {
            calls.incrementAndGet();
            return CompletableFuture.failedFuture(new IllegalStateException("SQS hiccup"));
        };
        try (var beat = heartbeat(Duration.ofMinutes(1)).start(failing)) {
            Thread.sleep(500);
        }
        assertThat(calls.get()).isGreaterThan(1);
    }

    private VisibilityHeartbeat heartbeat(Duration maxJobTime) {
        return new VisibilityHeartbeat(new HeartbeatSettings(30, Duration.ofMillis(50), maxJobTime));
    }

    private Visibility countCalls() {
        return seconds -> {
            calls.incrementAndGet();
            return CompletableFuture.completedFuture(null);
        };
    }
}
