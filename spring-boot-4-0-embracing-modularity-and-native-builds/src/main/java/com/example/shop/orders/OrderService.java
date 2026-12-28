package com.example.shop.orders;

import com.example.shop.inventory.InventoryService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final InventoryService inventoryService;
    private final boolean giftWrap;

    public OrderService(InventoryService inventoryService,
                        @Value("${shop.gift-wrap:false}") boolean giftWrap) {
        this.inventoryService = inventoryService;
        this.giftWrap = giftWrap;
    }

    public OrderResult placeOrder(String productId) {
        boolean accepted = inventoryService.getStock(productId) > 0;
        return new OrderResult(productId, accepted, accepted && giftWrap);
    }
}
