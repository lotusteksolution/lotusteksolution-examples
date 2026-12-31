package com.example.bookapi.dto;

import com.example.bookapi.entity.Book;

public record BookResponse(Long id, String title, String author, String isbn, String language) {

    public static BookResponse from(Book book) {
        return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(),
                book.getIsbn(), book.getLanguage());
    }
}
