package com.example.chunks;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Gatherers;
import java.util.stream.Stream;

public final class BatchSender {

    private BatchSender() {
    }

    /** Sends items in batches, with a limit on how many batches are in flight. */
    public static <T, R> List<R> sendAll(Stream<T> items, int batchSize, int maxConcurrent,
                                         Function<List<T>, R> send) {
        return items
                .gather(Gatherers.windowFixed(batchSize))
                .gather(Gatherers.mapConcurrent(maxConcurrent, send))
                .toList();
    }
}
