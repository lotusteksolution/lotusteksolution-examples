package com.example.java25;

import com.example.catalog.Lookup;
import com.example.catalog.ProductDetails;
import com.example.catalog.ProductDetails.Inventory;
import com.example.catalog.ProductDetails.Product;
import com.example.catalog.ProductDetails.Review;
import java.time.Duration;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Joiner;

public class ProductService {

    private final Lookup<Product> products;
    private final Lookup<Inventory> inventory;
    private final Lookup<Review> reviews;

    public ProductService(Lookup<Product> products, Lookup<Inventory> inventory, Lookup<Review> reviews) {
        this.products = products;
        this.inventory = inventory;
        this.reviews = reviews;
    }

    public ProductDetails getProductDetails(String id, Duration timeout) throws InterruptedException {

        try (var scope = StructuredTaskScope.open(
                Joiner.awaitAllSuccessfulOrThrow(), config -> config.withTimeout(timeout))) {
            var product = scope.fork(() -> products.fetch(id));
            var stock = scope.fork(() -> inventory.fetch(id));
            var review = scope.fork(() -> reviews.fetch(id));

            scope.join(); // waits, and throws if a lookup failed or time ran out

            return new ProductDetails(product.get(), stock.get(), review.get());
        }
    }
}
