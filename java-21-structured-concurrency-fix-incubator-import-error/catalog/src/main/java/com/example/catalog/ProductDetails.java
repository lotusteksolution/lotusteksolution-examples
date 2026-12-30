package com.example.catalog;

public record ProductDetails(Product product, Inventory inventory, Review review) {

    public record Product(String id, String name, double price) {}

    public record Inventory(String productId, int availableQty) {}

    public record Review(String productId, double rating, int reviewCount) {}
}
