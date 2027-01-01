package com.lotustek.loom;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class MonitorPinningCheck {

    /**
     * Spawns more virtual threads than CPU cores and blocks every thread inside its own
     * synchronized monitor on a shared barrier. Under Java 24+ (JEP 491), virtual threads
     * unmount while holding the monitor so all threads reach the barrier instead of deadlocking
     * the carrier pool.
     */
    public boolean allUnmountedInsideSynchronized(int threadCount, long timeoutSeconds)
            throws InterruptedException, ExecutionException {
        CountDownLatch barrier = new CountDownLatch(threadCount);
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Boolean>> futures = new ArrayList<>(threadCount);
            for (int i = 0; i < threadCount; i++) {
                Object monitor = new Object();
                futures.add(executor.submit(() -> {
                    synchronized (monitor) {
                        barrier.countDown();
                        return barrier.await(timeoutSeconds, TimeUnit.SECONDS);
                    }
                }));
            }
            return allTrue(futures);
        }
    }

    /**
     * ReentrantLock equivalent for codebases that still support Java 21 LTS.
     */
    public boolean allUnmountedInsideReentrantLock(int threadCount, long timeoutSeconds)
            throws InterruptedException, ExecutionException {
        CountDownLatch barrier = new CountDownLatch(threadCount);
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Boolean>> futures = new ArrayList<>(threadCount);
            for (int i = 0; i < threadCount; i++) {
                ReentrantLock lock = new ReentrantLock();
                futures.add(executor.submit(() -> {
                    lock.lock();
                    try {
                        barrier.countDown();
                        return barrier.await(timeoutSeconds, TimeUnit.SECONDS);
                    } finally {
                        lock.unlock();
                    }
                }));
            }
            return allTrue(futures);
        }
    }

    private boolean allTrue(List<Future<Boolean>> futures)
            throws InterruptedException, ExecutionException {
        for (Future<Boolean> future : futures) {
            if (!future.get()) {
                return false;
            }
        }
        return true;
    }
}
