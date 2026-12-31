package com.example.paging;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.IntStream;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository repository;

    public DataInitializer(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        // 50 products but only 5 different prices, so sorting by price has many ties
        List<Product> products = IntStream.rangeClosed(1, 50)
                .mapToObj(i -> new Product("Product " + i,
                        i % 2 == 0 ? "books" : "games",
                        BigDecimal.valueOf(10 + i % 5)))
                .toList();
        repository.saveAll(products);
    }
}
