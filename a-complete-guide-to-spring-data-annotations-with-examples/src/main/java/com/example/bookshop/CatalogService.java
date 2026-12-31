package com.example.bookshop;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CatalogService {

    private final BookRepository books;

    public CatalogService(BookRepository books) {
        this.books = books;
    }

    // Trap: inherits readOnly = true from the class, so the change is never saved
    public void renameAndLoseIt(Long bookId, String title) {
        Book book = books.findById(bookId).orElseThrow();
        book.setTitle(title);
    }

    // Fix: a plain @Transactional on the method overrides the class
    @Transactional
    public void rename(Long bookId, String title) {
        Book book = books.findById(bookId).orElseThrow();
        book.setTitle(title);
    }
}
