package com.example.breaker;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;

@RestController
public class StockController {

    private final InventoryClient inventoryClient;

    public StockController(InventoryClient inventoryClient) {
        this.inventoryClient = inventoryClient;
    }

    @GetMapping("/products/{sku}/stock")
    public Stock stock(@PathVariable String sku) {
        return inventoryClient.getStock(sku);
    }

    @ExceptionHandler(HttpClientErrorException.NotFound.class)
    ProblemDetail unknownProduct() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "No such product");
    }
}
