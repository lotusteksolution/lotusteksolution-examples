package com.lotusteksolution.lambda;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class LambdaDemo {

    static List<Product> sampleProducts() {
        return new ArrayList<>(List.of(
                new Product("Laptop", "Electronics", new BigDecimal("1200.00"), 5),
                new Product("Mouse", "Electronics", new BigDecimal("25.00"), 0),
                new Product("Desk", "Furniture", new BigDecimal("300.00"), 2),
                new Product("Lamp", "Furniture", new BigDecimal("45.00"), 10)));
    }

    public static void main(String[] args) {
        System.out.println("Addition: " + Calculator.calculate(10, 5, Calculator.ADDITION));
        System.out.println("Subtraction: " + Calculator.calculate(10, 5, Calculator.SUBTRACTION));
        System.out.println("Multiplication: " + Calculator.calculate(10, 5, (a, b) -> a * b));

        List<Product> products = sampleProducts();

        Predicate<Product> inStock = product -> product.stock() > 0;
        Predicate<Product> affordable = ProductCatalog.cheaperThan(new BigDecimal("100"));
        ProductCatalog.filter(products, inStock.and(affordable))
                .forEach(product -> System.out.println("In stock under 100: " + product.name()));

        System.out.println("By category: " + ProductCatalog.namesByCategory(products));
        System.out.println("In stock, cheapest first: " + ProductCatalog.namesInStock(products));
    }
}
