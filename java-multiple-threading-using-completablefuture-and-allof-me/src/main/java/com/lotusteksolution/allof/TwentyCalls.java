package com.lotusteksolution.allof;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.stream.IntStream;

/** Starts 20 blocking calls of 200 ms each and reports how many really ran at the same time. */
public class TwentyCalls {

    public record Report(long millis, int mostAtOnce) {
    }

    private final AtomicInteger running = new AtomicInteger();
    private final AtomicInteger mostAtOnce = new AtomicInteger();

    public static Report onDefaultPool() {
        TwentyCalls calls = new TwentyCalls();
        return calls.measure(() -> CompletableFuture.runAsync(calls::blockingCall));
    }

    public static Report on(Executor executor) {
        TwentyCalls calls = new TwentyCalls();
        return calls.measure(() -> CompletableFuture.runAsync(calls::blockingCall, executor));
    }

    private Report measure(Supplier<CompletableFuture<Void>> starter) {
        long start = System.nanoTime();
        List<CompletableFuture<Void>> futures = IntStream.range(0, 20)
                .mapToObj(i -> starter.get())
                .toList();
        CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
        return new Report((System.nanoTime() - start) / 1_000_000, mostAtOnce.get());
    }

    private void blockingCall() {
        mostAtOnce.accumulateAndGet(running.incrementAndGet(), Math::max);
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            running.decrementAndGet();
        }
    }

    public static void main(String[] args) {
        System.out.println("Java " + Runtime.version().feature()
                + ", " + Runtime.getRuntime().availableProcessors() + " cores"
                + ", common pool parallelism " + ForkJoinPool.commonPool().getParallelism());
        System.out.println("default pool:    " + onDefaultPool());
    }
}
