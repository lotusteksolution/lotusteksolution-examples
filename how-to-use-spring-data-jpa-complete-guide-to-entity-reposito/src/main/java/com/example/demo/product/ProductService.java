package com.example.demo.product;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = new Product(request.name(), request.price(), request.description());
        return ProductResponse.from(products.save(product));
    }

    @Transactional
    public Optional<ProductResponse> changePrice(Long id, BigDecimal newPrice) {
        return products.findById(id).map(product -> {
            product.changePrice(newPrice); // no save() needed
            return ProductResponse.from(product);
        });
    }

    public Optional<ProductResponse> find(Long id) {
        return products.findById(id).map(ProductResponse::from);
    }

    public List<ProductResponse> search(String text) {
        return products.findByNameContainingIgnoreCase(text).stream()
                .map(ProductResponse::from)
                .toList();
    }
}
