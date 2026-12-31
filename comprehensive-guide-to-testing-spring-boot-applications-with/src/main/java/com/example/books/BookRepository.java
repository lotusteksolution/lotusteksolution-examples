package com.example.books;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

@Repository
public class BookRepository {

    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public Book save(Book book) {
        Long id = book.id() != null ? book.id() : nextId.getAndIncrement();
        Book saved = new Book(id, book.title(), book.author(), book.price());
        books.put(id, saved);
        return saved;
    }

    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(books.get(id));
    }

    public boolean existsByTitle(String title) {
        return books.values().stream().anyMatch(book -> book.title().equalsIgnoreCase(title));
    }

    public void deleteAll() {
        books.clear();
    }
}
