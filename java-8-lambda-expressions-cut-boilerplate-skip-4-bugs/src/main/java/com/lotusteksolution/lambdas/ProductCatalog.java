package com.lotusteksolution.lambdas;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;

public class ProductCatalog {

    static List<Product> sampleProducts() {
        return new ArrayList<>(List.of(
                new Product("Laptop", "Electronics", new BigDecimal("1200.00"), 5),
                new Product("Mouse", "Electronics", new BigDecimal("25.00"), 0),
                new Product("Desk", "Furniture", new BigDecimal("300.00"), 2),
                new Product("Lamp", "Furniture", new BigDecimal("45.00"), 10)));
    }

    static List<Product> filter(List<Product> products, Predicate<Product> condition) {
        List<Product> matches = new ArrayList<>();
        for (Product product : products) {
            if (condition.test(product)) {
                matches.add(product);
            }
        }
        return matches;
    }

    static Predicate<Product> cheaperThan(BigDecimal limit) {
        return product -> product.price().compareTo(limit) < 0;
    }

    static void sortByPriceOldWay(List<Product> products) {
        Collections.sort(products, new Comparator<Product>() {
            @Override
            public int compare(Product a, Product b) {
                return a.price().compareTo(b.price());
            }
        });
    }

    static void sortByPrice(List<Product> products) {
        products.sort((a, b) -> a.price().compareTo(b.price()));
    }

    static void sortByCategoryThenPrice(List<Product> products) {
        products.sort(Comparator.comparing(Product::category)
                .thenComparing(Product::price));
    }

    static Map<String, List<String>> namesByCategory(List<Product> products) {
        Map<String, List<String>> result = new TreeMap<>();
        products.forEach(product -> result
                .computeIfAbsent(product.category(), key -> new ArrayList<>())
                .add(product.name()));
        return result;
    }

    static List<String> namesInStock(List<Product> products) {
        return products.stream()
                .filter(product -> product.stock() > 0)
                .sorted(Comparator.comparing(Product::price))
                .map(Product::name)
                .toList();
    }
}
