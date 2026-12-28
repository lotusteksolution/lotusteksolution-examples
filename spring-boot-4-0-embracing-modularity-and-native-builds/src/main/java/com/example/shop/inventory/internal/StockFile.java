package com.example.shop.inventory.internal;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.context.annotation.ImportRuntimeHints;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
@ImportRuntimeHints(StockFileHints.class)
public class StockFile {

    private final Map<String, Integer> quantities;

    StockFile(JsonMapper jsonMapper) throws IOException {
        try (InputStream in = new ClassPathResource("stock.json").getInputStream()) {
            StockItem[] items = jsonMapper.readValue(in, StockItem[].class);
            this.quantities = Arrays.stream(items)
                    .collect(Collectors.toMap(StockItem::productId, StockItem::quantity));
        }
    }

    public int quantityOf(String productId) {
        return quantities.getOrDefault(productId, 0);
    }
}
