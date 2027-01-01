package com.lotustek.loom;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntFunction;

public class RateLimitedGateway {

    private final Semaphore permits;
    private final AtomicInteger inFlight = new AtomicInteger();
    private final AtomicInteger peakInFlight = new AtomicInteger();

    public RateLimitedGateway(int maxConcurrentCalls) {
        if (maxConcurrentCalls < 1) {
            throw new IllegalArgumentException("maxConcurrentCalls must be at least 1");
        }
        this.permits = new Semaphore(maxConcurrentCalls);
    }

    public <T> List<T> executeAll(int taskCount, IntFunction<Callable<T>> taskFactory)
            throws InterruptedException, ExecutionException {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<T>> futures = new ArrayList<>(taskCount);
            for (int i = 0; i < taskCount; i++) {
                Callable<T> task = taskFactory.apply(i);
                futures.add(executor.submit(() -> runWithPermit(task)));
            }

            List<T> results = new ArrayList<>(taskCount);
            for (Future<T> future : futures) {
                results.add(future.get());
            }
            return results;
        }
    }

    private <T> T runWithPermit(Callable<T> task) throws Exception {
        permits.acquire();
        try {
            int current = inFlight.incrementAndGet();
            peakInFlight.accumulateAndGet(current, Math::max);
            try {
                return task.call();
            } finally {
                inFlight.decrementAndGet();
            }
        } finally {
            permits.release();
        }
    }

    public int peakInFlight() {
        return peakInFlight.get();
    }
}
