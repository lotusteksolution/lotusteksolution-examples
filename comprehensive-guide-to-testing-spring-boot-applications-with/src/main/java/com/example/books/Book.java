package com.example.books;

import java.math.BigDecimal;

public record Book(Long id, String title, String author, BigDecimal price) {
}
