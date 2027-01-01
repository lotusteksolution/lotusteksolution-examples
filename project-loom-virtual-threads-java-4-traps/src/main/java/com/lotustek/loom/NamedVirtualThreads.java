package com.lotustek.loom;

import java.util.concurrent.atomic.AtomicReference;

public class NamedVirtualThreads {

    public record ThreadReport(String name, boolean virtual, boolean daemon, long id) {
    }

    public ThreadReport runNamedTask(String threadName, Runnable work) throws InterruptedException {
        AtomicReference<ThreadReport> report = new AtomicReference<>();

        Thread worker = Thread.ofVirtual()
                .name(threadName)
                .start(() -> {
                    work.run();
                    Thread current = Thread.currentThread();
                    report.set(new ThreadReport(
                            current.getName(),
                            current.isVirtual(),
                            current.isDaemon(),
                            current.threadId()));
                });

        // Virtual threads are always daemon threads: join() keeps the caller alive until work finishes.
        worker.join();
        return report.get();
    }
}
