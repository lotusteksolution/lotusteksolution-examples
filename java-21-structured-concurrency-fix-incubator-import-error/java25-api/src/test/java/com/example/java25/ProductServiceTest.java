package com.example.java25;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.catalog.ProductDetails;
import com.example.catalog.ProductDetails.Inventory;
import com.example.catalog.ProductDetails.Product;
import com.example.catalog.ProductDetails.Review;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(20)
class ProductServiceTest {

    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final Product laptop = new Product("p1", "Laptop", 1299.99);
    private final Inventory stock = new Inventory("p1", 42);
    private final Review review = new Review("p1", 4.6, 128);

    @Test
    void combinesAllThreeLookups() throws Exception {
        var service = new ProductService(id -> laptop, id -> stock, id -> review);

        assertEquals(new ProductDetails(laptop, stock, review),
                service.getProductDetails("p1", TIMEOUT));
    }

    @Test
    void oneFailureCancelsTheSlowSiblingButThrowsAnotherType() {
        var reviewStarted = new CountDownLatch(1);
        var reviewInterrupted = new AtomicBoolean();
        var outage = new IllegalStateException("inventory is down");

        var service = new ProductService(
                id -> laptop,
                id -> {
                    reviewStarted.await();
                    throw outage;
                },
                id -> {
                    reviewStarted.countDown();
                    try {
                        Thread.sleep(Duration.ofMinutes(1));
                        return review;
                    } catch (InterruptedException e) {
                        reviewInterrupted.set(true);
                        throw e;
                    }
                });

        // Java 21 to 24 threw the checked ExecutionException here
        var error = assertThrows(StructuredTaskScope.FailedException.class,
                () -> service.getProductDetails("p1", TIMEOUT));

        assertSame(outage, error.getCause());
        assertTrue(reviewInterrupted.get());
    }

    @Test
    void theTimeoutIsNowAnUncheckedException() {
        var service = new ProductService(
                id -> laptop,
                id -> stock,
                id -> {
                    Thread.sleep(Duration.ofMinutes(1));
                    return review;
                });

        var error = assertThrows(StructuredTaskScope.TimeoutException.class,
                () -> service.getProductDetails("p1", Duration.ofMillis(200)));

        assertTrue(RuntimeException.class.isInstance(error));
    }
}
