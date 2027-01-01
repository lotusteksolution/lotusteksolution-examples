package com.lotusteksolution.lambdas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LambdaExamplesTest {

    @Test
    void lambdaMatchesAnonymousClass() {
        assertEquals(
                Calculator.calculate(10, 5, Calculator.OLD_ADDITION),
                Calculator.calculate(10, 5, Calculator.ADDITION));
        assertEquals(5, Calculator.calculate(10, 5, Calculator.SUBTRACTION));
        assertEquals(50, Calculator.calculate(10, 5, (a, b) -> a * b));
    }

    @Test
    void syntaxFormsProduceExpectedValues() {
        assertEquals("hello", LambdaSyntax.GREETING.get());
        assertEquals(6, LambdaSyntax.LENGTH.apply("lambda"));
        assertEquals(9, LambdaSyntax.SUM.apply(4, 5));
        assertEquals(20, LambdaSyntax.PRODUCT.apply(4, 5));
        assertEquals(18, LambdaSyntax.LARGER_DOUBLED.apply(4, 9));
        assertEquals(7, LambdaSyntax.DIFFERENCE.apply(10, 3));
        assertEquals("LAPTOP", LambdaSyntax.UPPERCASE_ONLY.apply("laptop", 42));
    }

    @Test
    void predicatesComposeWithAnd() {
        List<Product> products = ProductCatalog.sampleProducts();
        Predicate<Product> inStock = product -> product.stock() > 0;
        Predicate<Product> affordable = ProductCatalog.cheaperThan(new BigDecimal("100"));

        List<Product> matches = ProductCatalog.filter(products, inStock.and(affordable));

        assertEquals(1, matches.size());
        assertEquals("Lamp", matches.getFirst().name());
    }

    @Test
    void sortingWithLambdaMatchesOldComparator() {
        List<Product> oldSorted = ProductCatalog.sampleProducts();
        List<Product> lambdaSorted = ProductCatalog.sampleProducts();

        ProductCatalog.sortByPriceOldWay(oldSorted);
        ProductCatalog.sortByPrice(lambdaSorted);

        assertEquals(oldSorted, lambdaSorted);
        assertEquals(
                List.of("Mouse", "Lamp", "Desk", "Laptop"),
                lambdaSorted.stream().map(Product::name).toList());
    }

    @Test
    void sortByCategoryThenPriceAndGroupByCategory() {
        List<Product> products = ProductCatalog.sampleProducts();
        ProductCatalog.sortByCategoryThenPrice(products);

        assertEquals(
                List.of("Mouse", "Laptop", "Lamp", "Desk"),
                products.stream().map(Product::name).toList());

        Map<String, List<String>> grouped = ProductCatalog.namesByCategory(ProductCatalog.sampleProducts());
        assertEquals(
                Map.of(
                        "Electronics", List.of("Laptop", "Mouse"),
                        "Furniture", List.of("Desk", "Lamp")),
                grouped);
    }

    @Test
    void streamPipelineDoesNotMutateOriginalList() {
        List<Product> products = ProductCatalog.sampleProducts();
        List<String> names = ProductCatalog.namesInStock(products);

        assertEquals(List.of("Lamp", "Desk", "Laptop"), names);
        assertEquals("Laptop", products.getFirst().name());
    }

    @Test
    void thisRefersToEnclosingInstanceInLambdaOnly() {
        ScopeComparison scope = new ScopeComparison();

        assertSame(scope, scope.fromLambda().get());
        assertNotSame(scope, scope.fromAnonymousClass().get());
    }

    @Test
    void countInStockCountsMatchingProducts() {
        assertEquals(3L, CommonMistakes.countInStock(ProductCatalog.sampleProducts()));
    }

    @Test
    void readAllReadsFilesAndWrapsIOException(@TempDir Path tempDir) throws IOException {
        Path first = Files.writeString(tempDir.resolve("a.txt"), "alpha");
        Path second = Files.writeString(tempDir.resolve("b.txt"), "beta");

        assertEquals(List.of("alpha", "beta"), CommonMistakes.readAll(List.of(first, second)));

        Path missing = tempDir.resolve("missing.txt");
        UncheckedIOException thrown = assertThrows(
                UncheckedIOException.class,
                () -> CommonMistakes.readAll(List.of(missing)));
        assertInstanceOf(IOException.class, thrown.getCause());
    }

    @Test
    void subtractionComparatorOverflows() {
        // The smallest int must sort before 1, so compare() has to be negative
        assertTrue(CommonMistakes.BROKEN_ORDER.compare(Integer.MIN_VALUE, 1) > 0);
        assertTrue(CommonMistakes.SAFE_ORDER.compare(Integer.MIN_VALUE, 1) < 0);
    }

    @Test
    void removingInsideForEachThrowsWhileRemoveIfWorks() {
        List<Product> brokenList = ProductCatalog.sampleProducts();
        assertThrows(
                ConcurrentModificationException.class,
                () -> CommonMistakes.removeOutOfStockBroken(brokenList));

        List<Product> safeList = ProductCatalog.sampleProducts();
        CommonMistakes.removeOutOfStock(safeList);
        assertEquals(List.of("Laptop", "Desk", "Lamp"), safeList.stream().map(Product::name).toList());
    }
}
