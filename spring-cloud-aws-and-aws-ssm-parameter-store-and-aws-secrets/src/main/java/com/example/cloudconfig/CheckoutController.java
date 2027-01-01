package com.example.cloudconfig;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CheckoutController {

    private final MyAppProperties properties;

    public CheckoutController(MyAppProperties properties) {
        this.properties = properties;
    }

    @GetMapping("/checkout/settings")
    public CheckoutSettings settings() {
        return new CheckoutSettings(
                properties.feature().newCheckout(), properties.checkout().maxItems());
    }

    public record CheckoutSettings(boolean newCheckout, int maxItems) {
    }
}
