package com.example.scopes;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class Receipt {

    private final PriceCatalog catalog;
    private final List<String> items = new ArrayList<>();
    private int total;

    public Receipt(PriceCatalog catalog) {
        this.catalog = catalog;
    }

    public void add(String item) {
        total += catalog.priceOf(item);
        items.add(item);
    }

    public List<String> items() {
        return List.copyOf(items);
    }

    public int total() {
        return total;
    }
}
