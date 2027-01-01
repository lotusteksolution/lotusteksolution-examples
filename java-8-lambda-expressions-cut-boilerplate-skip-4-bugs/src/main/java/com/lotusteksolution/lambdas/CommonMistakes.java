package com.lotusteksolution.lambdas;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public class CommonMistakes {

    @FunctionalInterface
    interface ThrowingFunction<T, R, E extends Exception> {
        R apply(T input) throws E;
    }

    static <T, R> Function<T, R> wrapIO(ThrowingFunction<T, R, IOException> action) {
        return input -> {
            try {
                return action.apply(input);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        };
    }

    static long countInStock(List<Product> products) {
        // Does not compile because a lambda cannot reassign a local variable:
        // int count = 0;
        // products.forEach(product -> { if (product.stock() > 0) count++; });

        return products.stream()
                .filter(product -> product.stock() > 0)
                .count();
    }

    static List<String> readAll(List<Path> files) {
        // Does not compile because Files.readString throws checked IOException:
        // return files.stream().map(Files::readString).toList();

        return files.stream()
                .map(wrapIO(Files::readString))
                .toList();
    }

    static final Comparator<Integer> BROKEN_ORDER = (a, b) -> a - b;
    static final Comparator<Integer> SAFE_ORDER = Integer::compare;

    static void removeOutOfStockBroken(List<Product> products) {
        products.forEach(product -> {
            if (product.stock() == 0) {
                products.remove(product);
            }
        });
    }

    static void removeOutOfStock(List<Product> products) {
        products.removeIf(product -> product.stock() == 0);
    }
}
