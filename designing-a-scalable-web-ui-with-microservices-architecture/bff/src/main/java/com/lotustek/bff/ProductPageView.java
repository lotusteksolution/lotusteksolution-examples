package com.lotustek.bff;

import java.util.List;

public record ProductPageView(
        ProductSummary product,
        SectionResult<InventoryView> inventory,
        SectionResult<List<ReviewView>> reviews,
        boolean degraded) {

    public record ProductSummary(
            String id,
            String name,
            int priceCents,
            String description) {}

    public record InventoryView(
            int availableCount,
            boolean inStock) {}

    public record ReviewView(
            String id,
            String author,
            int rating,
            String comment) {}

    public record SectionResult<T>(
            String status,
            T data,
            String message) {

        public static <T> SectionResult<T> ok(T data) {
            return new SectionResult<>("OK", data, null);
        }

        public static <T> SectionResult<T> unavailable(T fallback, String message) {
            return new SectionResult<>("UNAVAILABLE", fallback, message);
        }
    }
}
