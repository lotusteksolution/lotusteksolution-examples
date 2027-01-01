package com.lotustek.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.lotustek.account.AccountModels.AccountOutcome;
import com.lotustek.account.AccountModels.AccountUnavailable;
import com.lotustek.account.AccountModels.CompleteAccount;
import com.lotustek.account.AccountModels.PartialAccount;
import com.lotustek.account.AccountModels.SummaryResponse;
import com.lotustek.account.AccountModels.Tier;
import com.lotustek.account.AccountModels.TransactionStats;
import com.lotustek.account.AccountModels.UserProfile;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

class AccountAggregatorTest {

    private final AccountAggregator aggregator = new AccountAggregator();

    @Test
    void loadStrictRunsSubtasksConcurrentlyAndFormatsPremiumSummary() throws Exception {
        // Both subtasks must reach the latch at the same time; sequential execution would time out.
        CountDownLatch bothStarted = new CountDownLatch(2);

        AccountOutcome outcome = aggregator.loadStrict(
                () -> {
                    bothStarted.countDown();
                    assertTrue(bothStarted.await(1, TimeUnit.SECONDS));
                    return new UserProfile("Alice", Tier.PREMIUM);
                },
                () -> {
                    bothStarted.countDown();
                    assertTrue(bothStarted.await(1, TimeUnit.SECONDS));
                    return new TransactionStats(5, 42550);
                },
                Duration.ofSeconds(2));

        assertInstanceOf(CompleteAccount.class, outcome);

        SummaryResponse response = AccountResponseMapper.toResponse(outcome);
        assertEquals(200, response.statusCode());
        assertEquals("VIP Alice: 5 transactions ($425.50)", response.message());
    }

    @Test
    void loadStrictCancelsSlowSiblingWhenProfileFails() throws Exception {
        CountDownLatch siblingStarted = new CountDownLatch(1);
        CountDownLatch siblingCancelled = new CountDownLatch(1);
        AtomicBoolean wasInterrupted = new AtomicBoolean(false);

        AccountOutcome outcome = aggregator.loadStrict(
                () -> {
                    siblingStarted.await(1, TimeUnit.SECONDS);
                    throw new IllegalStateException("Profile service returned 500");
                },
                () -> {
                    siblingStarted.countDown();
                    try {
                        Thread.sleep(5_000);
                        return new TransactionStats(10, 10000);
                    } catch (InterruptedException e) {
                        wasInterrupted.set(true);
                        siblingCancelled.countDown();
                        throw e;
                    }
                },
                Duration.ofSeconds(2));

        assertTrue(siblingCancelled.await(1, TimeUnit.SECONDS), "Sibling subtask was not cancelled");
        assertTrue(wasInterrupted.get(), "Sibling thread should have been interrupted");

        AccountUnavailable unavailable = assertInstanceOf(AccountUnavailable.class, outcome);
        assertEquals("FAILED", unavailable.code());

        SummaryResponse response = AccountResponseMapper.toResponse(outcome);
        assertEquals(503, response.statusCode());
        assertEquals("Profile service returned 500", response.message());
    }

    @Test
    void loadStrictCancelsSubtasksAndReturns504OnTimeout() throws Exception {
        AtomicBoolean profileInterrupted = new AtomicBoolean(false);

        AccountOutcome outcome = aggregator.loadStrict(
                () -> {
                    try {
                        Thread.sleep(2_000);
                        return new UserProfile("Slow", Tier.STANDARD);
                    } catch (InterruptedException e) {
                        profileInterrupted.set(true);
                        throw e;
                    }
                },
                () -> new TransactionStats(1, 500),
                Duration.ofMillis(100));

        assertTrue(profileInterrupted.get(), "Timed-out subtask should be interrupted on scope close");

        AccountUnavailable unavailable = assertInstanceOf(AccountUnavailable.class, outcome);
        assertEquals("TIMEOUT", unavailable.code());

        SummaryResponse response = AccountResponseMapper.toResponse(outcome);
        assertEquals(504, response.statusCode());
        assertTrue(response.message().contains("100 ms"));
    }

    @Test
    void loadResilientReturnsPartialAccountWhenTransactionsFail() throws Exception {
        AccountOutcome outcome = aggregator.loadResilient(
                () -> new UserProfile("Bob", Tier.STANDARD),
                () -> {
                    throw new RuntimeException("Ledger DB down");
                },
                Duration.ofSeconds(2));

        assertInstanceOf(PartialAccount.class, outcome);

        SummaryResponse response = AccountResponseMapper.toResponse(outcome);
        assertEquals(206, response.statusCode());
        assertEquals("Welcome Bob (transactions unavailable: Ledger DB down)", response.message());
    }

    @Test
    void loadResilientReturns503WhenProfileFails() throws Exception {
        AccountOutcome outcome = aggregator.loadResilient(
                () -> {
                    throw new IllegalStateException("Auth store offline");
                },
                () -> new TransactionStats(2, 1500),
                Duration.ofSeconds(2));

        AccountUnavailable unavailable = assertInstanceOf(AccountUnavailable.class, outcome);
        assertEquals("FAILED", unavailable.code());

        SummaryResponse response = AccountResponseMapper.toResponse(outcome);
        assertEquals(503, response.statusCode());
        assertEquals("Auth store offline", response.message());
    }

    @Test
    void mapperHandlesStandardEmptyAndNullOutcomes() {
        SummaryResponse standardWithTx = AccountResponseMapper.toResponse(
                new CompleteAccount(new UserProfile("Carol", Tier.STANDARD), new TransactionStats(3, 1999)));
        assertEquals(200, standardWithTx.statusCode());
        assertEquals("Carol (STANDARD): 3 transactions ($19.99)", standardWithTx.message());

        SummaryResponse noTx = AccountResponseMapper.toResponse(
                new CompleteAccount(new UserProfile("Dan", Tier.PREMIUM), new TransactionStats(0, 0)));
        assertEquals(200, noTx.statusCode());
        assertEquals("Welcome Dan, no transactions yet", noTx.message());

        SummaryResponse nullOutcome = AccountResponseMapper.toResponse(null);
        assertEquals(400, nullOutcome.statusCode());
        assertEquals("Missing account outcome", nullOutcome.message());
    }
}
