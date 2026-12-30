package com.example.products;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

@Repository
public class ProductStore {

    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public ProductStore() {
        create("Laptop", new BigDecimal("1200.00"));
        create("Phone", new BigDecimal("800.00"));
    }

    public List<Product> search(BigDecimal minPrice, String name) {
        return products.values().stream()
                .filter(p -> p.price().compareTo(minPrice) >= 0)
                .filter(p -> name == null || p.name().equalsIgnoreCase(name))
                .sorted(Comparator.comparingLong(Product::id))
                .toList();
    }

    public Optional<Product> find(long id) {
        return Optional.ofNullable(products.get(id));
    }

    public Product create(String name, BigDecimal price) {
        Product product = new Product(nextId.getAndIncrement(), name, price);
        products.put(product.id(), product);
        return product;
    }

    public Optional<Product> update(long id, String name, BigDecimal price) {
        return Optional.ofNullable(
                products.computeIfPresent(id, (key, old) -> new Product(key, name, price)));
    }

    public boolean delete(long id) {
        return products.remove(id) != null;
    }
}
