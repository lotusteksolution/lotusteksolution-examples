package com.lotustek.bff;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bff/products")
@CrossOrigin(origins = "http://localhost:5173")
public class ProductPageController {

    private final ProductPageAggregator aggregator;

    public ProductPageController(ProductPageAggregator aggregator) {
        this.aggregator = aggregator;
    }

    @GetMapping("/{productId}")
    public ProductPageView getProductPage(@PathVariable String productId) {
        return aggregator.loadProductPage(productId);
    }
}
