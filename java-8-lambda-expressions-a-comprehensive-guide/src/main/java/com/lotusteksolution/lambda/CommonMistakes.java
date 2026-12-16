package com.lotusteksolution.lambda;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

public class CommonMistakes {

    static long countInStock(List<Product> products) {
        // Does not compile, because the lambda changes a local variable:
        // int count = 0;
        // products.forEach(product -> { if (product.stock() > 0) count++; });

        return products.stream()
                .filter(product -> product.stock() > 0)
                .count();
    }

    static List<String> readAll(List<Path> files) {
        // Does not compile, because Files.readString throws IOException:
        // return files.stream().map(file -> Files.readString(file)).toList();

        return files.stream()
                .map(file -> readUnchecked(file))
                .toList();
    }

    private static String readUnchecked(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static final Comparator<Integer> BROKEN_ORDER = (a, b) -> a - b;
    static final Comparator<Integer> SAFE_ORDER = (a, b) -> Integer.compare(a, b);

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
