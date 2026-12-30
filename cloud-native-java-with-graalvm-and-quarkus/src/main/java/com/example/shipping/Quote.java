package com.example.shipping;

import java.math.BigDecimal;

public record Quote(String carrier, int kg, BigDecimal price) {
}
