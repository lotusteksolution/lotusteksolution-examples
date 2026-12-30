package com.example.sales;

import java.time.LocalDate;

public record Order(
    String id,
    LocalDate date,
    String customer,
    String product,
    String category,
    int amountCents,
    String status) {
}
