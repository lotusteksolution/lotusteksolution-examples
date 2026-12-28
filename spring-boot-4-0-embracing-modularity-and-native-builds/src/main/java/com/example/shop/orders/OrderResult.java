package com.example.shop.orders;

public record OrderResult(String productId, boolean accepted, boolean giftWrapped) {
}
