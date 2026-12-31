package com.example.payments;

import com.fasterxml.jackson.annotation.JsonTypeName;
import java.util.Objects;

@JsonTypeName("bank")
public record BankTransferPayment(SensitiveNumber account, String bankCode)
        implements PaymentMethod {

    public BankTransferPayment {
        Objects.requireNonNull(account, "account");
        Objects.requireNonNull(bankCode, "bankCode");
    }
}
