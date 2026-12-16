package com.lotusteksolution.lambda;

import java.math.BigDecimal;

public record Product(String name, String category, BigDecimal price, int stock) {
}
