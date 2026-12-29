package com.example.wallet;

import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    public record Payment(long id, long accountId, BigDecimal amount) {
    }

    private final JdbcClient jdbc;
    private final BalanceService balances;

    public PaymentService(JdbcClient jdbc, BalanceService balances) {
        this.jdbc = jdbc;
        this.balances = balances;
    }

    @Transactional
    public Payment pay(String idempotencyKey, long accountId, BigDecimal amount) {
        Optional<Long> newId = jdbc.sql("""
                INSERT INTO payments (idempotency_key, account_id, amount)
                VALUES (:key, :accountId, :amount)
                ON CONFLICT (idempotency_key) DO NOTHING
                RETURNING id
                """)
                .param("key", idempotencyKey).param("accountId", accountId).param("amount", amount)
                .query(Long.class).optional();

        if (newId.isEmpty()) {
            return existingPayment(idempotencyKey, accountId, amount);
        }

        // Only the container that inserted the row gets here
        balances.withdraw(accountId, amount);
        jdbc.sql("INSERT INTO outbox (payload) VALUES (:payload)")
                .param("payload", "payment-created:" + newId.get())
                .update();
        return new Payment(newId.get(), accountId, amount);
    }

    private Payment existingPayment(String key, long accountId, BigDecimal amount) {
        Payment saved = jdbc.sql("SELECT id, account_id, amount FROM payments WHERE idempotency_key = :key")
                .param("key", key)
                .query(Payment.class).single();
        if (saved.accountId() != accountId || saved.amount().compareTo(amount) != 0) {
            throw new IllegalArgumentException("Idempotency key was already used for a different payment");
        }
        return saved;
    }
}
