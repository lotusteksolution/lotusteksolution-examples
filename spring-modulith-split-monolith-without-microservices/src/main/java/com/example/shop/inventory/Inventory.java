package com.example.shop.inventory;

import com.example.shop.inventory.internal.StockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The only type other modules may use from the inventory module. */
@Service
public class Inventory {

    private final StockRepository stock;

    public Inventory(StockRepository stock) {
        this.stock = stock;
    }

    @Transactional
    public void reserve(String sku, int quantity) {
        if (!stock.take(sku, quantity)) {
            throw new OutOfStockException(sku);
        }
    }
}
