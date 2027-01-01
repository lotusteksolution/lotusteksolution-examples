package com.lotusteksolution.functional;

import java.math.BigDecimal;

public record Order(String id, BigDecimal total, boolean paid, boolean cancelled) {
}
