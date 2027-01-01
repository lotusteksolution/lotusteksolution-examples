package com.lotusteksolution.allof;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Runs in its own JVM with -XX:ActiveProcessorCount=2 (see pom.xml). */
@Tag("two-cores")
class TwoCoreMachineTest {

    @Test
    void defaultPoolQueuesBlockingCallsSinceJava25() {
        assertEquals(2, Runtime.getRuntime().availableProcessors());

        TwentyCalls.Report report = TwentyCalls.onDefaultPool();

        if (Runtime.version().feature() >= 25) {
            assertTrue(report.mostAtOnce() <= 2, report.toString());
            assertTrue(report.millis() >= 1900, report.toString());
        } else {
            assertEquals(20, report.mostAtOnce());
        }
    }

    @Test
    void virtualThreadsRunAllTwentyAtOnce() {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            TwentyCalls.Report report = TwentyCalls.on(executor);

            assertEquals(20, report.mostAtOnce());
            assertTrue(report.millis() < 1000, report.toString());
        }
    }
}
