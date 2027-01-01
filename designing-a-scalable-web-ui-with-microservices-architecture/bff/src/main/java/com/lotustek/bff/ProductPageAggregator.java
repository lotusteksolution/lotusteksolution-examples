package com.lotustek.bff;

import com.lotustek.bff.ProductPageView.InventoryView;
import com.lotustek.bff.ProductPageView.ProductSummary;
import com.lotustek.bff.ProductPageView.ReviewView;
import com.lotustek.bff.ProductPageView.SectionResult;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductPageAggregator {

    private static final ParameterizedTypeReference<List<DownstreamReview>> REVIEW_LIST_TYPE =
            new ParameterizedTypeReference<>() {};

    private final RestClient restClient;
    private final DownstreamProperties props;
    private final ExecutorService executor;

    public ProductPageAggregator(
            RestClient downstreamRestClient,
            DownstreamProperties props,
            ExecutorService bffFanOutExecutor) {
        this.restClient = downstreamRestClient;
        this.props = props;
        this.executor = bffFanOutExecutor;
    }

    public ProductPageView loadProductPage(String productId) {
        CompletableFuture<DownstreamProduct> catalogFuture = CompletableFuture.supplyAsync(
                () -> fetchCatalogProduct(productId), executor);

        CompletableFuture<SectionResult<InventoryView>> inventoryFuture = CompletableFuture.supplyAsync(
                () -> fetchInventorySafely(productId), executor);

        CompletableFuture<SectionResult<List<ReviewView>>> reviewsFuture = CompletableFuture.supplyAsync(
                () -> fetchReviewsSafely(productId), executor);

        DownstreamProduct rawProduct = awaitCriticalCatalog(productId, catalogFuture, inventoryFuture, reviewsFuture);
        SectionResult<InventoryView> inventory = inventoryFuture.join();
        SectionResult<List<ReviewView>> reviews = reviewsFuture.join();

        ProductSummary product = new ProductSummary(
                rawProduct.id(),
                rawProduct.name(),
                rawProduct.priceCents(),
                rawProduct.description());

        boolean degraded = !"OK".equals(inventory.status()) || !"OK".equals(reviews.status());
        return new ProductPageView(product, inventory, reviews, degraded);
    }

    private DownstreamProduct awaitCriticalCatalog(
            String productId,
            CompletableFuture<DownstreamProduct> catalogFuture,
            CompletableFuture<?>... optionalFutures) {
        try {
            DownstreamProduct product = catalogFuture.join();
            if (product == null) {
                cancelAll(optionalFutures);
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + productId);
            }
            return product;
        } catch (CompletionException ex) {
            cancelAll(optionalFutures);
            if (ex.getCause() instanceof HttpClientErrorException.NotFound) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + productId);
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Catalog service is unavailable");
        }
    }

    private DownstreamProduct fetchCatalogProduct(String productId) {
        return restClient.get()
                .uri(props.catalogUrl() + "/catalog/products/{id}", productId)
                .retrieve()
                .body(DownstreamProduct.class);
    }

    private SectionResult<InventoryView> fetchInventorySafely(String productId) {
        try {
            DownstreamInventory raw = restClient.get()
                    .uri(props.inventoryUrl() + "/inventory/{id}", productId)
                    .retrieve()
                    .body(DownstreamInventory.class);

            if (raw == null) {
                return SectionResult.unavailable(null, "Live stock check is temporarily unavailable.");
            }
            return SectionResult.ok(new InventoryView(raw.availableCount(), raw.availableCount() > 0));
        } catch (Exception ex) {
            return SectionResult.unavailable(null, "Live stock check is temporarily unavailable.");
        }
    }

    private SectionResult<List<ReviewView>> fetchReviewsSafely(String productId) {
        try {
            List<DownstreamReview> raw = restClient.get()
                    .uri(props.reviewsUrl() + "/reviews/{id}", productId)
                    .retrieve()
                    .body(REVIEW_LIST_TYPE);

            List<ReviewView> safeReviews = raw == null
                    ? List.of()
                    : raw.stream()
                            .map(r -> new ReviewView(r.id(), r.author(), r.rating(), r.comment()))
                            .toList();
            return SectionResult.ok(safeReviews);
        } catch (Exception ex) {
            return SectionResult.unavailable(List.of(), "Customer reviews are temporarily unavailable.");
        }
    }

    private void cancelAll(CompletableFuture<?>... futures) {
        for (CompletableFuture<?> future : futures) {
            future.cancel(true);
        }
    }

    record DownstreamProduct(
            String id,
            String name,
            int priceCents,
            String description,
            int internalCostCents) {}

    record DownstreamInventory(
            String productId,
            int availableCount,
            String warehouseBinCode) {}

    record DownstreamReview(
            String id,
            String author,
            int rating,
            String comment,
            String reviewerEmail) {}
}
