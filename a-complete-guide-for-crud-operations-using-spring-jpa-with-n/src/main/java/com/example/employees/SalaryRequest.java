package com.example.employees;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record SalaryRequest(
        @NotNull Long version,
        @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal salary) {
}
