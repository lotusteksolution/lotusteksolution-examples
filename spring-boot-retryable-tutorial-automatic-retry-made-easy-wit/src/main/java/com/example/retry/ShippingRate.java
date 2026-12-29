package com.example.retry;

import java.math.BigDecimal;

public record ShippingRate(String zip, BigDecimal price, boolean estimated) {
}
