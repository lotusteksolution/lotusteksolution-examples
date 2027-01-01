package com.lotusteksolution.allof;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.function.Supplier;

public final class Futures {

    private Futures() {
    }

    /** Waits for every future, then returns the values in the order of the input list. */
    public static <T> CompletableFuture<List<T>> allAsList(List<CompletableFuture<T>> futures) {
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new))
                .thenApply(ignored -> futures.stream()
                        .map(CompletableFuture::join)
                        .toList());
    }

    /** Fails as soon as one future fails, and cancels the rest. */
    public static <T> CompletableFuture<List<T>> allOrNothing(List<CompletableFuture<T>> futures) {
        CompletableFuture<List<T>> all = allAsList(futures);
        all.whenComplete((values, error) -> {
            if (error != null) {
                futures.forEach(future -> future.cancel(true));
            }
        });
        futures.forEach(future -> future.whenComplete((value, error) -> {
            if (error != null) {
                all.completeExceptionally(error);
            }
        }));
        return all;
    }

    /** Like supplyAsync, but a cancel or a timeout also interrupts the thread doing the work. */
    public static <T> CompletableFuture<T> supplyInterruptibly(Supplier<T> work, ExecutorService executor) {
        CompletableFuture<T> result = new CompletableFuture<>();
        Future<?> task = executor.submit(() -> {
            try {
                result.complete(work.get());
            } catch (Throwable error) {
                result.completeExceptionally(error);
            }
        });
        result.whenComplete((value, error) -> {
            if (error != null) {
                task.cancel(true);
            }
        });
        return result;
    }
}
