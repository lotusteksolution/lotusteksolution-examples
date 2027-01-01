package com.lotustek.streams;

public record OrderItem(String sku, String category, int quantity, int unitPriceCents) {

    public int lineTotalCents() {
        return quantity * unitPriceCents;
    }
}
