package com.example.payments;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public record SensitiveNumber(String value) {

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public SensitiveNumber {
        if (value == null || !value.matches("[A-Z0-9]{8,34}")) {
            // Never put the rejected value in the message: it ends up in logs too.
            throw new IllegalArgumentException("number must be 8 to 34 letters or digits");
        }
    }

    @JsonValue
    public String masked() {
        return "****" + value.substring(value.length() - 4);
    }

    @Override
    public String toString() {
        return masked();
    }
}
