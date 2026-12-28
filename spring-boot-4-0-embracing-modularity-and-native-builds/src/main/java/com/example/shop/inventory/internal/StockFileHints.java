package com.example.shop.inventory.internal;

import org.springframework.aot.hint.BindingReflectionHintsRegistrar;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;

class StockFileHints implements RuntimeHintsRegistrar {

    @Override
    public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
        // Put the file inside the executable
        hints.resources().registerPattern("stock.json");
        // Let Jackson call the record's constructor and accessors
        new BindingReflectionHintsRegistrar()
                .registerReflectionHints(hints.reflection(), StockItem.class);
    }
}
