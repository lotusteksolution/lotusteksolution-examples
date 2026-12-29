package com.example.wallet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.wallet.broken.BrokenPatterns;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.jdbc.core.simple.JdbcClient;

@Timeout(60)
class TwoContainersTest {

    static EmbeddedPostgres postgres;
    static ConfigurableApplicationContext containerA;
    static ConfigurableApplicationContext containerB;

    @BeforeAll
    static void startTwoContainersOnOneDatabase() throws Exception {
        postgres = EmbeddedPostgres.start();
        // Started at the same moment, like two ECS tasks in one deployment
        var a = CompletableFuture.supplyAsync(TwoContainersTest::startContainer);
        var b = CompletableFuture.supplyAsync(TwoContainersTest::startContainer);
        containerA = a.get();
        containerB = b.get();
    }

    static ConfigurableApplicationContext startContainer() {
        return new SpringApplicationBuilder(WalletApplication.class).run(
                "--spring.datasource.url=" + postgres.getJdbcUrl("postgres", "postgres"),
                "--spring.datasource.username=postgres",
                "--spring.datasource.hikari.maximum-pool-size=10",
                "--outbox.initial-delay=1h");
    }

    @AfterAll
    static void stop() throws Exception {
        if (containerA != null) containerA.close();
        if (containerB != null) containerB.close();
        postgres.close();
    }

    // ---------- the broken versions ----------

    @Test
    void readThenWriteLosesDeposits() throws Exception {
        Long id = newAccount("0");

        hammer(400, container -> container.getBean(BrokenPatterns.class)
                .readThenWriteDeposit(id, BigDecimal.ONE));

        System.out.println("RESULT read-then-write balance after 400 deposits: " + balance(id));
        assertThat(balance(id)).isLessThan(new BigDecimal("400"));
    }

    @Test
    void retryInsideTheTransactionNeverRetries() {
        Long id = newAccount("0");
        AtomicInteger attempts = new AtomicInteger();

        assertThatThrownBy(() -> containerA.getBean(BrokenPatterns.class)
                .retryInsideTransaction(id, account -> {
                    attempts.incrementAndGet();
                    containerB.getBean(BalanceService.class).deposit(id, BigDecimal.TEN);
                    account.setOwner("Ann");
                }))
                .isInstanceOf(OptimisticLockingFailureException.class);

        assertThat(attempts).hasValue(1);
    }

    @Test
    void transferInArgumentOrderDeadlocks() throws Exception {
        Long x = newAccount("100");
        Long y = newAccount("100");
        CyclicBarrier bothHoldOneLock = new CyclicBarrier(2);

        List<Throwable> failures = failuresOf(List.of(
                () -> containerA.getBean(BrokenPatterns.class)
                        .transferInArgumentOrder(x, y, BigDecimal.ONE, () -> await(bothHoldOneLock)),
                () -> containerB.getBean(BrokenPatterns.class)
                        .transferInArgumentOrder(y, x, BigDecimal.ONE, () -> await(bothHoldOneLock))));

        assertThat(failures).singleElement().satisfies(failure -> {
            assertThat(failure).isInstanceOf(PessimisticLockingFailureException.class);
            assertThat(failure).rootCause().hasMessageContaining("deadlock detected");
        });
    }

    @Test
    void sessionLockLeaksThroughTheConnectionPool() throws Exception {
        BrokenPatterns a = containerA.getBean(BrokenPatterns.class);
        assertThat(a.sessionLock(42)).isTrue();

        // Another request is using the connection that owns the lock
        try (Connection busy = containerA.getBean(DataSource.class).getConnection()) {
            assertThat(a.sessionUnlock(42)).isFalse();
        }

        assertThat(containerB.getBean(BrokenPatterns.class).sessionLock(42)).isFalse();
    }

    // ---------- the fixed versions ----------

    @Test
    void atomicUpdateKeepsEveryDeposit() throws Exception {
        Long id = newAccount("0");

        hammer(400, container -> container.getBean(BalanceService.class).deposit(id, BigDecimal.ONE));

        assertThat(balance(id)).isEqualByComparingTo("400");
    }

    @Test
    void retryAroundTheTransactionKeepsBothChanges() {
        Long id = newAccount("0");
        AtomicInteger attempts = new AtomicInteger();

        containerA.getBean(AccountEditor.class).edit(id, account -> {
            if (attempts.incrementAndGet() == 1) {
                // Container B commits between A's read and A's write
                containerB.getBean(BalanceService.class).deposit(id, BigDecimal.TEN);
            }
            account.setOwner("Ann");
        });

        assertThat(attempts).hasValue(2);
        Account saved = containerB.getBean(AccountRepository.class).findById(id).orElseThrow();
        assertThat(saved.getOwner()).isEqualTo("Ann");
        assertThat(saved.getBalance()).isEqualByComparingTo("10");
    }

    @Test
    void orderedLocksSurviveOppositeTransfers() throws Exception {
        Long x = newAccount("1000");
        Long y = newAccount("1000");
        AtomicInteger turn = new AtomicInteger();

        hammer(200, container -> {
            boolean forward = turn.getAndIncrement() % 2 == 0;
            container.getBean(BalanceService.class)
                    .transfer(forward ? x : y, forward ? y : x, BigDecimal.ONE);
        });

        assertThat(balance(x)).isEqualByComparingTo("1000");
        assertThat(balance(y)).isEqualByComparingTo("1000");
    }

    @Test
    void sameIdempotencyKeyChargesOnce() throws Exception {
        Long id = newAccount("100");

        hammer(20, container -> container.getBean(PaymentService.class)
                .pay("order-1001", id, new BigDecimal("30")));

        assertThat(balance(id)).isEqualByComparingTo("70");
        assertThatThrownBy(() -> containerB.getBean(PaymentService.class)
                .pay("order-1001", id, new BigDecimal("99")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void secondContainerSkipsRowsTheFirstIsSending() throws Exception {
        JdbcClient jdbc = containerA.getBean(JdbcClient.class);
        jdbc.sql("DELETE FROM outbox").update();
        jdbc.sql("INSERT INTO outbox (payload) SELECT 'event-' || n FROM generate_series(1, 20) n").update();

        RecordingSender senderA = containerA.getBean(RecordingSender.class);
        RecordingSender senderB = containerB.getBean(RecordingSender.class);
        CountDownLatch aIsSending = new CountDownLatch(1);
        CountDownLatch bIsDone = new CountDownLatch(1);
        senderA.beforeSend = () -> {
            aIsSending.countDown();
            await(bIsDone);
        };

        var a = CompletableFuture.runAsync(() -> containerA.getBean(OutboxPublisher.class).publishBatch());
        await(aIsSending);
        containerB.getBean(OutboxPublisher.class).publishBatch();
        bIsDone.countDown();
        a.get();

        assertThat(senderA.sent).hasSize(10);
        assertThat(senderB.sent).hasSize(10).doesNotContainAnyElementsOf(senderA.sent);
    }

    @Test
    void transactionLockIsReleasedAtCommit() {
        SingleRun a = containerA.getBean(SingleRun.class);
        SingleRun b = containerB.getBean(SingleRun.class);

        boolean ranOnA = a.ifNotRunning("report", () ->
                assertThat(b.ifNotRunning("report", () -> { })).isFalse());

        assertThat(ranOnA).isTrue();
        assertThat(b.ifNotRunning("report", () -> { })).isTrue();
    }

    @Test
    void dailyJobRunsOnceAndMovesOnIfTheFirstContainerFails() throws Exception {
        LocalDate day = LocalDate.of(2026, 12, 29);
        AtomicInteger runs = new AtomicInteger();

        assertThatThrownBy(() -> containerA.getBean(SingleRun.class).oncePerDay("invoices", day, () -> {
            throw new IllegalStateException("task was stopped");
        })).isInstanceOf(IllegalStateException.class);

        hammer(20, container -> container.getBean(SingleRun.class)
                .oncePerDay("invoices", day, runs::incrementAndGet));

        assertThat(runs).hasValue(1);
    }

    @Test
    void bothContainersStartedButTheMigrationRanOnce() {
        Integer applied = containerA.getBean(JdbcClient.class)
                .sql("SELECT count(*) FROM flyway_schema_history WHERE version = '1'")
                .query(Integer.class).single();
        assertThat(applied).isEqualTo(1);
    }

    // ---------- helpers ----------

    interface ContainerCall {
        void on(ConfigurableApplicationContext container);
    }

    /** Runs the call many times at once, split evenly over both containers. */
    static void hammer(int calls, ContainerCall call) throws Exception {
        List<Runnable> tasks = new ArrayList<>();
        for (int i = 0; i < calls; i++) {
            var container = i % 2 == 0 ? containerA : containerB;
            tasks.add(() -> call.on(container));
        }
        assertThat(failuresOf(tasks)).isEmpty();
    }

    static List<Throwable> failuresOf(List<Runnable> tasks) throws Exception {
        ExecutorService threads = Executors.newFixedThreadPool(16);
        try {
            List<Callable<Object>> calls = tasks.stream().map(Executors::callable).toList();
            List<Throwable> failures = new ArrayList<>();
            for (Future<Object> future : threads.invokeAll(calls)) {
                try {
                    future.get();
                } catch (ExecutionException ex) {
                    failures.add(ex.getCause());
                }
            }
            return failures;
        } finally {
            threads.shutdownNow();
        }
    }

    static Long newAccount(String balance) {
        return containerA.getBean(AccountRepository.class)
                .save(new Account("Bob", new BigDecimal(balance))).getId();
    }

    static BigDecimal balance(Long id) {
        return containerA.getBean(AccountRepository.class).findById(id).orElseThrow().getBalance();
    }

    static void await(CyclicBarrier barrier) {
        try {
            barrier.await(20, TimeUnit.SECONDS);
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    static void await(CountDownLatch latch) {
        try {
            assertThat(latch.await(20, TimeUnit.SECONDS)).isTrue();
        } catch (InterruptedException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
