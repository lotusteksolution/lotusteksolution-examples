package com.example.java21;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.catalog.ProductDetails.Inventory;
import com.example.catalog.ProductDetails.Product;
import com.example.catalog.ProductDetails.Review;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.TimeoutException;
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
    void runsAllThreeLookupsAtTheSameTime() throws Exception {
        var allStarted = new CountDownLatch(3);
        var service = new ProductService(
                id -> meet(allStarted, laptop),
                id -> meet(allStarted, stock),
                id -> meet(allStarted, review));

        var details = service.getProductDetails("p1", TIMEOUT);

        assertEquals(laptop, details.product());
        assertEquals(stock, details.inventory());
        assertEquals(review, details.review());
    }

    @Test
    void oneFailureCancelsTheSlowSibling() {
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

        var error = assertThrows(ExecutionException.class,
                () -> service.getProductDetails("p1", TIMEOUT));

        assertSame(outage, error.getCause());
        assertTrue(reviewInterrupted.get());
    }

    @Test
    void aLookupThatSwallowsTheInterruptHoldsUpTheCaller() {
        var reviewStarted = new CountDownLatch(1);
        var ranToTheEnd = new AtomicBoolean();

        var service = new ProductService(
                id -> laptop,
                id -> {
                    reviewStarted.await();
                    throw new IllegalStateException("inventory is down");
                },
                id -> {
                    reviewStarted.countDown();
                    try {
                        Thread.sleep(Duration.ofMinutes(1));
                    } catch (InterruptedException e) {
                        // swallowed: the lookup carries on as if nothing happened
                    }
                    Thread.sleep(300);
                    ranToTheEnd.set(true);
                    return review;
                });

        assertThrows(ExecutionException.class, () -> service.getProductDetails("p1", TIMEOUT));

        assertTrue(ranToTheEnd.get()); // the error reached us only after the lookup was done
    }

    @Test
    void aSlowLookupHitsTheDeadline() {
        var service = new ProductService(
                id -> laptop,
                id -> stock,
                id -> {
                    Thread.sleep(Duration.ofMinutes(1));
                    return review;
                });

        assertThrows(TimeoutException.class,
                () -> service.getProductDetails("p1", Duration.ofMillis(200)));
    }

    @Test
    void skippingThrowIfFailedHidesTheRealError() throws Exception {
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            var stock = scope.fork(() -> {
                throw new IllegalArgumentException("unknown product");
            });
            scope.join(); // no throwIfFailed()

            var error = assertThrows(IllegalStateException.class, stock::get);

            assertEquals(null, error.getCause());
            assertFalse(String.valueOf(error.getMessage()).contains("unknown product"));
        }
    }

    private static <T> T meet(CountDownLatch latch, T value) throws InterruptedException {
        latch.countDown();
        latch.await(); // only returns once all three lookups are running
        return value;
    }
}
