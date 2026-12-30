package com.example.java21;

import com.example.catalog.Lookup;
import com.example.catalog.ProductDetails;
import com.example.catalog.ProductDetails.Inventory;
import com.example.catalog.ProductDetails.Product;
import com.example.catalog.ProductDetails.Review;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.TimeoutException;

public class ProductService {

    private final Lookup<Product> products;
    private final Lookup<Inventory> inventory;
    private final Lookup<Review> reviews;

    public ProductService(Lookup<Product> products, Lookup<Inventory> inventory, Lookup<Review> reviews) {
        this.products = products;
        this.inventory = inventory;
        this.reviews = reviews;
    }

    public ProductDetails getProductDetails(String id, Duration timeout)
            throws InterruptedException, ExecutionException, TimeoutException {

        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            var product = scope.fork(() -> products.fetch(id));
            var stock = scope.fork(() -> inventory.fetch(id));
            var review = scope.fork(() -> reviews.fetch(id));

            scope.joinUntil(Instant.now().plus(timeout)); // wait for all, or for the first failure
            scope.throwIfFailed();                        // rethrow that failure

            return new ProductDetails(product.get(), stock.get(), review.get());
        }
    }
}
