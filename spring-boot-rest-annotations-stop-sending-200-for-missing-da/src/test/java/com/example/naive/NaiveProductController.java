package com.example.naive;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** The usual tutorial controller. It compiles, it runs, and it lies to its clients. */
@RestController
@RequestMapping("/naive/products")
public class NaiveProductController {

    private final Map<Long, NaiveProduct> products = new HashMap<>();

    public NaiveProductController() {
        products.put(1L, new NaiveProduct(1L, "Laptop", 1200.00));
        products.put(2L, new NaiveProduct(2L, "Phone", 800.00));
    }

    @GetMapping("/{id}")
    public NaiveProduct getProductById(@PathVariable Long id) {
        return products.get(id);
    }

    @PostMapping
    public NaiveProduct createProduct(@RequestBody NaiveProduct product) {
        products.put(product.getId(), product);
        return product;
    }

    @PutMapping("/{id}")
    public NaiveProduct updateProduct(@PathVariable Long id, @RequestBody NaiveProduct product) {
        products.put(id, product);
        return product;
    }

    @DeleteMapping("/{id}")
    public String deleteProduct(@PathVariable Long id) {
        products.remove(id);
        return "Product with ID " + id + " deleted successfully.";
    }

    @GetMapping("/filter")
    public Collection<NaiveProduct> filter(@RequestParam(required = false) double minPrice) {
        return products.values().stream().filter(p -> p.getPrice() >= minPrice).toList();
    }

    @GetMapping("/flag")
    public String flag(@RequestParam(required = false) boolean inStock) {
        return "inStock=" + inStock;
    }
}
