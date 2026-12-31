package com.example.trap;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NaiveProductController {

    private final NaiveProductRepository products;

    public NaiveProductController(NaiveProductRepository products) {
        this.products = products;
    }

    @PostMapping("/products")
    public NaiveProduct create(@RequestBody NaiveProduct product) {
        return products.save(product);
    }
}
