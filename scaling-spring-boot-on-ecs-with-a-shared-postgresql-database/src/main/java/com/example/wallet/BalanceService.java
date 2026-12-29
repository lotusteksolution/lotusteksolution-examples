package com.example.wallet;

import java.math.BigDecimal;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BalanceService {

    private final JdbcClient jdbc;
    private final AccountRepository accounts;

    public BalanceService(JdbcClient jdbc, AccountRepository accounts) {
        this.jdbc = jdbc;
        this.accounts = accounts;
    }

    // One row, simple math: let a single UPDATE do the read and the write
    @Transactional
    public void deposit(Long accountId, BigDecimal amount) {
        jdbc.sql("""
                UPDATE accounts SET balance = balance + :amount, version = version + 1
                WHERE id = :id
                """)
                .param("amount", amount).param("id", accountId)
                .update();
    }

    @Transactional
    public void withdraw(Long accountId, BigDecimal amount) {
        int rows = jdbc.sql("""
                UPDATE accounts SET balance = balance - :amount, version = version + 1
                WHERE id = :id AND balance >= :amount
                """)
                .param("amount", amount).param("id", accountId)
                .update();
        if (rows == 0) {
            throw new InsufficientFundsException(accountId);
        }
    }

    // Two rows: lock both, always the lowest id first
    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        Account first = accounts.findByIdForUpdate(Math.min(fromId, toId)).orElseThrow();
        Account second = accounts.findByIdForUpdate(Math.max(fromId, toId)).orElseThrow();

        Account from = first.getId().equals(fromId) ? first : second;
        Account to = from == first ? second : first;
        from.withdraw(amount);
        to.deposit(amount);
    }
}
