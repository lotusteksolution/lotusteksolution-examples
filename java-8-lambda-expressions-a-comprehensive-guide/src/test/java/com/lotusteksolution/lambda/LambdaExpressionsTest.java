package com.lotusteksolution.lambda;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

class LambdaExpressionsTest {

    private final List<Product> products = LambdaDemo.sampleProducts();

    private static List<String> names(List<Product> products) {
        return products.stream().map(Product::name).toList();
    }

    @Test
    void lambdaBehavesLikeTheAnonymousClass() {
        assertEquals(15, Calculator.calculate(10, 5, Calculator.OLD_ADDITION));
        assertEquals(15, Calculator.calculate(10, 5, Calculator.ADDITION));
        assertEquals(5, Calculator.calculate(10, 5, Calculator.SUBTRACTION));
        assertEquals(50, Calculator.calculate(10, 5, (a, b) -> a * b));
    }

    @Test
    void everySyntaxFormWorks() {
        assertEquals("hello", LambdaSyntax.GREETING.get());
        assertEquals(4, LambdaSyntax.LENGTH.apply("java"));
        assertEquals(7, LambdaSyntax.SUM.apply(3, 4));
        assertEquals(12, LambdaSyntax.PRODUCT.apply(3, 4));
        assertEquals(8, LambdaSyntax.LARGER_DOUBLED.apply(3, 4));
    }

    @Test
    void oneFilterMethodHandlesAnyCondition() {
        Predicate<Product> inStock = product -> product.stock() > 0;
        Predicate<Product> affordable = ProductCatalog.cheaperThan(new BigDecimal("100"));

        assertEquals(List.of("Laptop", "Desk", "Lamp"), names(ProductCatalog.filter(products, inStock)));
        assertEquals(List.of("Mouse", "Lamp"), names(ProductCatalog.filter(products, affordable)));
        assertEquals(List.of("Lamp"), names(ProductCatalog.filter(products, inStock.and(affordable))));
    }

    @Test
    void bothSortsGiveTheSameOrder() {
        List<Product> oldWay = LambdaDemo.sampleProducts();
        ProductCatalog.sortByPriceOldWay(oldWay);
        ProductCatalog.sortByPrice(products);

        assertEquals(List.of("Mouse", "Lamp", "Desk", "Laptop"), names(products));
        assertEquals(oldWay, products);
    }

    @Test
    void sortsByCategoryThenPrice() {
        ProductCatalog.sortByCategoryThenPrice(products);
        assertEquals(List.of("Mouse", "Laptop", "Lamp", "Desk"), names(products));
    }

    @Test
    void groupsAndStreams() {
        assertEquals(
                Map.of("Electronics", List.of("Laptop", "Mouse"), "Furniture", List.of("Desk", "Lamp")),
                ProductCatalog.namesByCategory(products));
        assertEquals(List.of("Lamp", "Desk", "Laptop"), ProductCatalog.namesInStock(products));
    }

    @Test
    void thisMeansTheEnclosingObjectInsideALambda() {
        ThisExample example = new ThisExample();
        assertSame(example, example.fromLambda().get());
        assertNotSame(example, example.fromAnonymousClass().get());
    }

    @Test
    void countsWithoutChangingALocalVariable() {
        assertEquals(3, CommonMistakes.countInStock(products));
    }

    @Test
    void wrapsCheckedExceptions(@TempDir Path folder) throws IOException {
        Path file = Files.writeString(folder.resolve("a.txt"), "content");
        assertEquals(List.of("content"), CommonMistakes.readAll(List.of(file)));
        assertThrows(UncheckedIOException.class,
                () -> CommonMistakes.readAll(List.of(folder.resolve("missing.txt"))));
    }

    @Test
    void subtractionComparatorOverflows() {
        // The smallest int must sort before 1, so compare() has to be negative
        assertTrue(CommonMistakes.BROKEN_ORDER.compare(Integer.MIN_VALUE, 1) > 0);
        assertTrue(CommonMistakes.SAFE_ORDER.compare(Integer.MIN_VALUE, 1) < 0);
    }

    @Test
    void removeIfIsSafeButRemovingInsideForEachIsNot() {
        assertThrows(ConcurrentModificationException.class,
                () -> CommonMistakes.removeOutOfStockBroken(LambdaDemo.sampleProducts()));

        CommonMistakes.removeOutOfStock(products);
        assertEquals(List.of("Laptop", "Desk", "Lamp"), names(products));
    }
}
