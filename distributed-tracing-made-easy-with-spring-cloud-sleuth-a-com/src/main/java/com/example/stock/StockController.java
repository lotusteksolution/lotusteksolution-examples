package com.example.stock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class StockController {

    private static final Logger log = LoggerFactory.getLogger(StockController.class);

    @GetMapping("/stock/{sku}")
    int stock(@PathVariable String sku) {
        log.info("Checking stock for {}", sku);
        return 7;
    }
}
