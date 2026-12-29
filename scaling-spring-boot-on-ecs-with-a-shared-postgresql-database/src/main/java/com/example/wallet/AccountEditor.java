package com.example.wallet;

import java.util.function.Consumer;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountEditor {

    private final AccountRepository accounts;

    public AccountEditor(AccountRepository accounts) {
        this.accounts = accounts;
    }

    // Retry wraps the transaction: every attempt gets a new transaction and a fresh read
    @Retryable(includes = OptimisticLockingFailureException.class,
            maxRetries = 4, delay = 20, jitter = 10, multiplier = 2)
    @Transactional
    public void edit(Long accountId, Consumer<Account> change) {
        Account account = accounts.findById(accountId).orElseThrow();
        change.accept(account);
    }
}
