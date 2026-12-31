package com.example.scopes;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ShopController {

    private final PriceCatalog catalog;
    private final Cart cart;               // proxy: finds the cart of this session
    private final RequestInfo requestInfo; // proxy: finds the object of this request
    private final CheckoutService checkoutService;
    private final AuditLog auditLog;

    public ShopController(PriceCatalog catalog, Cart cart, RequestInfo requestInfo,
                          CheckoutService checkoutService, AuditLog auditLog) {
        this.catalog = catalog;
        this.cart = cart;
        this.requestInfo = requestInfo;
        this.checkoutService = checkoutService;
        this.auditLog = auditLog;
    }

    @PostMapping("/cart/{item}")
    public List<String> add(@PathVariable String item) {
        catalog.priceOf(item); // 404 for an unknown item
        cart.add(item);
        return cart.items();
    }

    @GetMapping("/cart")
    public List<String> cart() {
        return cart.items();
    }

    @PostMapping("/checkout")
    public CheckoutResponse checkout() {
        Receipt receipt = checkoutService.checkout(cart.takeAll());
        auditLog.record(requestInfo.id(), receipt.total());
        return new CheckoutResponse(requestInfo.id(), receipt.items(), receipt.total());
    }

    public record CheckoutResponse(String requestId, List<String> items, int total) {
    }
}
