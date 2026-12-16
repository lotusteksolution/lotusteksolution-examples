package com.lotusteksolution.orders.after;

import com.lotusteksolution.orders.StockLevel;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AvailabilityController {

    private final InventoryClient inventory;

    public AvailabilityController(InventoryClient inventory) {
        this.inventory = inventory;
    }

    @GetMapping("/availability/{sku}")
    public StockLevel availability(@PathVariable String sku) {
        return inventory.getStock(sku);
    }
}
