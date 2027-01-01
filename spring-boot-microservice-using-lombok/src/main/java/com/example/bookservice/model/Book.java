package com.example.bookservice.model;

import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.time.Instant;

@Getter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Builder(toBuilder = true)
public class Book {

    @EqualsAndHashCode.Include
    private final String id;

    private final String title;
    private final String author;

    @Builder.Default
    private final boolean available = true;

    @Builder.Default
    private final Instant createdAt = Instant.now();
}
