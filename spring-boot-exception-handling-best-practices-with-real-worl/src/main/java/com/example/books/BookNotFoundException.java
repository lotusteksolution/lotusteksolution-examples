package com.example.books;

public class BookNotFoundException extends RuntimeException {

    private final Long bookId;

    public BookNotFoundException(Long bookId) {
        super("Book with ID " + bookId + " not found");
        this.bookId = bookId;
    }

    public Long getBookId() {
        return bookId;
    }
}
