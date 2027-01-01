package com.lotusteksolution.lambdas;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Predicate;

public class DemoApp {

    public static void main(String[] args) {
        System.out.println("Addition: " + Calculator.calculate(10, 5, Calculator.ADDITION));
        System.out.println("Subtraction: " + Calculator.calculate(10, 5, Calculator.SUBTRACTION));
        System.out.println("Multiplication: " + Calculator.calculate(10, 5, (a, b) -> a * b));

        List<Product> products = ProductCatalog.sampleProducts();
        Predicate<Product> inStock = product -> product.stock() > 0;
        Predicate<Product> affordable = ProductCatalog.cheaperThan(new BigDecimal("100"));

        ProductCatalog.filter(products, inStock.and(affordable))
                .forEach(product -> System.out.println("In stock under 100: " + product.name()));

        System.out.println("By category: " + ProductCatalog.namesByCategory(products));
        System.out.println("In stock, cheapest first: " + ProductCatalog.namesInStock(products));
    }
}
