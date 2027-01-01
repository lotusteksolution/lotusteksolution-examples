package com.example.shop;

import java.math.BigDecimal;

public record Order(String customer, BigDecimal total) {
}
