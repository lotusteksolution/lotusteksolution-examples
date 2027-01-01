package com.example.employees;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateEmployeeRequest(
        @NotNull Long version,
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 50) String department,
        @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal salary) {
}
