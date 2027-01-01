package com.example.bookservice.dto;

import com.example.bookservice.model.Book;

import java.time.Instant;

public record BookResponse(
        String id,
        String title,
        String author,
        boolean available,
        Instant createdAt
) {
    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.isAvailable(),
                book.getCreatedAt()
        );
    }
}
