package com.example.wallet.broken;

import com.example.wallet.Account;
import com.example.wallet.AccountRepository;
import java.math.BigDecimal;
import java.util.function.Consumer;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Code that looks right and passes with one container. Do not copy: the tests show how each one fails. */
@Component
public class BrokenPatterns {

    private final JdbcClient jdbc;
    private final AccountRepository accounts;

    public BrokenPatterns(JdbcClient jdbc, AccountRepository accounts) {
        this.jdbc = jdbc;
        this.accounts = accounts;
    }

    // Lost update: another container can write between the SELECT and the UPDATE
    @Transactional
    public void readThenWriteDeposit(Long accountId, BigDecimal amount) {
        BigDecimal balance = jdbc.sql("SELECT balance FROM accounts WHERE id = :id")
                .param("id", accountId).query(BigDecimal.class).single();
        jdbc.sql("UPDATE accounts SET balance = :balance WHERE id = :id")
                .param("balance", balance.add(amount)).param("id", accountId).update();
    }

    // The version check runs at commit, after this method has returned: the catch never fires
    @Transactional
    public void retryInsideTransaction(Long accountId, Consumer<Account> change) {
        for (int attempt = 1; ; attempt++) {
            try {
                Account account = accounts.findById(accountId).orElseThrow();
                change.accept(account);
                accounts.save(account);
                return;
            } catch (OptimisticLockingFailureException ex) {
                if (attempt >= 3) {
                    throw ex;
                }
            }
        }
    }

    // Deadlock: A to B and B to A lock the same two rows in opposite order
    @Transactional
    public void transferInArgumentOrder(Long fromId, Long toId, BigDecimal amount, Runnable betweenLocks) {
        Account from = accounts.findByIdForUpdate(fromId).orElseThrow();
        betweenLocks.run();
        Account to = accounts.findByIdForUpdate(toId).orElseThrow();
        from.withdraw(amount);
        to.deposit(amount);
    }

    // Session locks belong to a connection, and each call may borrow a different one from the pool
    public boolean sessionLock(long key) {
        return jdbc.sql("SELECT pg_try_advisory_lock(:key)")
                .param("key", key).query(Boolean.class).single();
    }

    public boolean sessionUnlock(long key) {
        return jdbc.sql("SELECT pg_advisory_unlock(:key)")
                .param("key", key).query(Boolean.class).single();
    }
}
