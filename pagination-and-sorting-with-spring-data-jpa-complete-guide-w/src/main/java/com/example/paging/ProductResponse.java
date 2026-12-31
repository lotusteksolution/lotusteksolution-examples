package com.example.paging;

import java.math.BigDecimal;

public record ProductResponse(Long id, String name, String category, BigDecimal price) {

    static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getName(),
                product.getCategory(), product.getPrice());
    }
}
