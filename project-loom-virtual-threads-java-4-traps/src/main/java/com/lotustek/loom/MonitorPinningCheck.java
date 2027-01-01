package com.lotustek.loom;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class MonitorPinningCheck {

    /**
     * Proves JEP 491 (Java 24+): more virtual threads than CPU carrier threads can
     * simultaneously block inside synchronized blocks without pinning or deadlocking.
     */
    public int runConcurrentlyInsideSynchronized(int taskCount) throws InterruptedException, ExecutionException {
        CyclicBarrier allArrived = new CyclicBarrier(taskCount);

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Integer>> futures = new ArrayList<>(taskCount);
            for (int i = 0; i < taskCount; i++) {
                final Object perTaskMonitor = new Object();
                futures.add(executor.submit(() -> {
                    synchronized (perTaskMonitor) {
                        allArrived.await(5, TimeUnit.SECONDS);
                        return 1;
                    }
                }));
            }

            int completed = 0;
            for (Future<Integer> future : futures) {
                completed += future.get();
            }
            return completed;
        }
    }
}
