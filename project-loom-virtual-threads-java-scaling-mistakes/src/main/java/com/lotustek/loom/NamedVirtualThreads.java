package com.lotustek.loom;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class NamedVirtualThreads {

    public record ThreadSnapshot(String name, long threadId, boolean virtual, boolean daemon) {}

    public List<ThreadSnapshot> runNamedBatch(int count) throws InterruptedException {
        Thread.Builder.OfVirtual builder = Thread.ofVirtual().name("order-worker-", 1);
        List<ThreadSnapshot> snapshots = new CopyOnWriteArrayList<>();
        List<Thread> threads = new ArrayList<>(count);

        for (int i = 0; i < count; i++) {
            Thread thread = builder.start(() -> {
                Thread current = Thread.currentThread();
                snapshots.add(new ThreadSnapshot(
                        current.getName(),
                        current.threadId(),
                        current.isVirtual(),
                        current.isDaemon()));
            });
            threads.add(thread);
        }

        // Virtual threads are always daemon threads; join them so work finishes before exit.
        for (Thread thread : threads) {
            thread.join();
        }
        return List.copyOf(snapshots);
    }
}
