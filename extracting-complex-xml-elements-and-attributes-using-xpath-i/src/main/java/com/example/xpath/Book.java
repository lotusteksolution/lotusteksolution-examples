package com.example.xpath;

import java.util.List;
import java.util.Optional;

public record Book(
        String id,
        String title,
        int year,
        List<String> authors,
        Optional<String> publisher) {
}
