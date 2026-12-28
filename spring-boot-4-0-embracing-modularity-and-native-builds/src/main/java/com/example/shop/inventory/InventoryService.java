package com.example.shop.inventory;

import com.example.shop.inventory.internal.StockFile;
import org.springframework.stereotype.Service;

@Service
public class InventoryService {

    private final StockFile stockFile;

    public InventoryService(StockFile stockFile) {
        this.stockFile = stockFile;
    }

    public int getStock(String productId) {
        return stockFile.quantityOf(productId);
    }
}
