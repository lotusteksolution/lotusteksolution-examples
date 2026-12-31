package com.example.payments;

import java.math.BigDecimal;
import java.math.RoundingMode;

final class Money {

    private Money() {}

    static BigDecimal percent(BigDecimal amount, String percent) {
        return amount.multiply(new BigDecimal(percent))
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }
}
