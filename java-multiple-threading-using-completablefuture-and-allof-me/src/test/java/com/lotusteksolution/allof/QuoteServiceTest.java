package com.lotusteksolution.allof;

import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(20)
class QuoteServiceTest {

    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    private final CountDownLatch release = new CountDownLatch(1);
    private final CountDownLatch slowStarted = new CountDownLatch(1);
    private final CountDownLatch slowInterrupted = new CountDownLatch(1);

    @AfterEach
    void stop() {
        release.countDown();
        executor.close();
    }

    /** "slow" hangs until released, "broken" fails, every other shop answers at once. */
    private Quote fakeShop(String shop) {
        if (shop.equals("slow")) {
            slowStarted.countDown();
            await(release);
        }
        if (shop.equals("broken")) {
            await(slowStarted);
            throw new IllegalArgumentException("broken shop");
        }
        return new Quote(shop, 500);
    }

    private void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            slowInterrupted.countDown();
            throw new IllegalStateException(e);
        }
    }

    @Test
    void callsOverlapAndResultsKeepTheInputOrder() {
        // Each call waits for the other two, so this only finishes if all three overlap.
        CountDownLatch allStarted = new CountDownLatch(3);
        QuoteService service = new QuoteService(shop -> {
            allStarted.countDown();
            await(allStarted);
            return new Quote(shop, 500);
        }, executor);

        List<Quote> quotes = service.fetchAll(List.of("books", "music", "games")).join();

        assertEquals(List.of("books", "music", "games"), quotes.stream().map(Quote::shop).toList());
    }

    @Test
    void allOfWaitsForTheSlowCallEvenAfterAnotherFailed() throws Exception {
        CompletableFuture<Quote> broken = CompletableFuture.supplyAsync(() -> fakeShop("broken"), executor);
        CompletableFuture<Quote> slow = CompletableFuture.supplyAsync(() -> fakeShop("slow"), executor);
        CompletableFuture<Void> all = CompletableFuture.allOf(broken, slow);

        assertThrows(CompletionException.class, broken::join);
        Thread.sleep(200);
        assertFalse(all.isDone());

        release.countDown();
        CompletionException error = assertThrows(CompletionException.class, all::join);
        assertInstanceOf(IllegalArgumentException.class, error.getCause());
    }

    @Test
    void cancelDoesNotInterruptASupplyAsyncTask() throws Exception {
        CompletableFuture<Quote> slow = CompletableFuture.supplyAsync(() -> fakeShop("slow"), executor);
        assertTrue(slowStarted.await(5, SECONDS));

        slow.cancel(true);

        assertTrue(slow.isCancelled());
        assertFalse(slowInterrupted.await(300, MILLISECONDS));
    }

    @Test
    void timeoutKeepsTheGoodResultsAndStopsTheSlowCall() throws Exception {
        QuoteService service = new QuoteService(this::fakeShop, executor);

        List<ShopResult> results = service
                .fetchAvailable(List.of("books", "slow", "broken"), Duration.ofMillis(500))
                .join();

        assertEquals(List.of(
                new ShopResult.Found(new Quote("books", 500)),
                new ShopResult.Missing("slow", "TimeoutException"),
                new ShopResult.Missing("broken", "IllegalArgumentException")), results);
        assertTrue(slowInterrupted.await(5, SECONDS));
    }

    @Test
    void allOrNothingFailsAtOnceAndInterruptsTheRest() throws Exception {
        QuoteService service = new QuoteService(this::fakeShop, executor);

        // "slow" is never released: only fail-fast can end this join().
        CompletionException error = assertThrows(CompletionException.class,
                () -> service.fetchAllOrNothing(List.of("slow", "broken")).join());

        assertInstanceOf(IllegalArgumentException.class, error.getCause());
        assertTrue(slowInterrupted.await(5, SECONDS));
    }

    @Test
    void joiningInsideTheSameStreamRunsCallsOneByOne() {
        AtomicInteger running = new AtomicInteger();
        AtomicInteger mostAtOnce = new AtomicInteger();
        QuoteClient client = shop -> {
            mostAtOnce.accumulateAndGet(running.incrementAndGet(), Math::max);
            Quote quote = new SimulatedShops(Duration.ofMillis(50)).fetch(shop);
            running.decrementAndGet();
            return quote;
        };

        List<Quote> quotes = List.of("books", "music", "games").stream()
                .map(shop -> CompletableFuture.supplyAsync(() -> client.fetch(shop), executor))
                .map(CompletableFuture::join)
                .toList();

        assertEquals(3, quotes.size());
        assertEquals(1, mostAtOnce.get());
    }
}
