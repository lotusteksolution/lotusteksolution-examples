package com.example.scopes;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service // no @Scope, so this is a singleton
public class PriceCatalog {

    private final Map<String, Integer> prices = Map.of("keyboard", 80, "mouse", 25);

    public int priceOf(String item) {
        Integer price = prices.get(item);
        if (price == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown item: " + item);
        }
        return price;
    }
}
