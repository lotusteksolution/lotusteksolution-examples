package com.example.products;

import java.math.BigDecimal;

/** What the API returns. The server owns the id. */
public record Product(long id, String name, BigDecimal price) {
}
