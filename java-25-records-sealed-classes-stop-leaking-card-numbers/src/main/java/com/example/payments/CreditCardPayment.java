package com.example.payments;

import com.fasterxml.jackson.annotation.JsonTypeName;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

@JsonTypeName("card")
public record CreditCardPayment(SensitiveNumber number, String holderName, YearMonth expiry)
        implements PaymentMethod {

    public CreditCardPayment {
        Objects.requireNonNull(number, "number");
        Objects.requireNonNull(holderName, "holderName");
        Objects.requireNonNull(expiry, "expiry");
    }

    /** Accepts what a checkout form sends, e.g. "12/28". */
    public CreditCardPayment(String number, String holderName, String expiry) {
        if (!expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            throw new IllegalArgumentException("expiry must look like 12/28");
        }
        var month = YearMonth.parse(expiry, DateTimeFormatter.ofPattern("MM/yy"));
        this(new SensitiveNumber(number), holderName, month);
    }
}
