package com.lotusteksolution.reports;

import java.util.Map;
import java.util.TreeMap;
import java.util.function.Supplier;

public class ExporterRegistry {
    private final Map<String, Supplier<? extends Exporter>> makers = new TreeMap<>();

    public ExporterRegistry register(String name, Supplier<? extends Exporter> maker) {
        if (makers.putIfAbsent(name, maker) != null) {
            throw new IllegalStateException("Exporter already registered: " + name);
        }
        return this;
    }

    public Exporter create(String name) {
        Supplier<? extends Exporter> maker = makers.get(name);
        if (maker == null) {
            throw new IllegalArgumentException(
                    "Unknown exporter: " + name + ". Registered: " + makers.keySet());
        }
        return maker.get();
    }
}
