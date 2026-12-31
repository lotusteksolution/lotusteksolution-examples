package com.example.payments;

import java.math.BigDecimal;

public sealed interface PaymentResult {

    record Approved(BigDecimal amount, String paidWith) implements PaymentResult {}

    record Pending(BigDecimal amount, String waitingFor) implements PaymentResult {}

    record Declined(String reason) implements PaymentResult {}
}
