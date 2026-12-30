package com.example.products;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/** What a client may send. There is no id field, so a client cannot choose one. */
public record ProductRequest(
        @NotBlank String name,
        @NotNull @PositiveOrZero BigDecimal price) {
}
