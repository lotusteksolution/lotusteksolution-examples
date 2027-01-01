package com.lotusteksolution.allof;

public sealed interface ShopResult {

    record Found(Quote quote) implements ShopResult {
    }

    record Missing(String shop, String reason) implements ShopResult {
    }
}
