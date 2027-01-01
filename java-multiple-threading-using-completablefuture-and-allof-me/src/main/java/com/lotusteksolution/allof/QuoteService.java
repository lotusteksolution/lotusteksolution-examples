package com.lotusteksolution.allof;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

public class QuoteService {

    private final QuoteClient client;
    private final ExecutorService executor;

    public QuoteService(QuoteClient client, ExecutorService executor) {
        this.client = client;
        this.executor = executor;
    }

    /** Every quote, or an error once all calls have ended. */
    public CompletableFuture<List<Quote>> fetchAll(List<String> shops) {
        List<CompletableFuture<Quote>> futures = shops.stream()
                .map(shop -> CompletableFuture.supplyAsync(() -> client.fetch(shop), executor))
                .toList();
        return Futures.allAsList(futures);
    }

    /** Whatever arrived in time, plus a reason for each shop that is missing. */
    public CompletableFuture<List<ShopResult>> fetchAvailable(List<String> shops, Duration timeout) {
        List<CompletableFuture<ShopResult>> futures = shops.stream()
                .map(shop -> fetchOne(shop, timeout))
                .toList();
        return Futures.allAsList(futures);
    }

    private CompletableFuture<ShopResult> fetchOne(String shop, Duration timeout) {
        return Futures.supplyInterruptibly(() -> client.fetch(shop), executor)
                .orTimeout(timeout.toMillis(), TimeUnit.MILLISECONDS)
                .handle((quote, error) -> error == null
                        ? new ShopResult.Found(quote)
                        : new ShopResult.Missing(shop, error.getClass().getSimpleName()));
    }

    /** Every quote, or an error the moment one call fails. The other calls are stopped. */
    public CompletableFuture<List<Quote>> fetchAllOrNothing(List<String> shops) {
        List<CompletableFuture<Quote>> futures = shops.stream()
                .map(shop -> Futures.supplyInterruptibly(() -> client.fetch(shop), executor))
                .toList();
        return Futures.allOrNothing(futures);
    }
}
