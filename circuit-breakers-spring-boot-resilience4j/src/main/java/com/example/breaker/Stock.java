package com.example.breaker;

/** {@code available} is null when we could not ask the inventory service. */
public record Stock(String sku, Integer available) {

    static Stock unknown(String sku) {
        return new Stock(sku, null);
    }
}
