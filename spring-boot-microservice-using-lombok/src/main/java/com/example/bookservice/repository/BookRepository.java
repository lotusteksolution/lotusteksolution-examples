package com.example.bookservice.repository;

import com.example.bookservice.model.Book;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class BookRepository {

    private final Map<String, Book> store = new ConcurrentHashMap<>();

    public List<Book> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Book::getCreatedAt).thenComparing(Book::getId))
                .toList();
    }

    public Optional<Book> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    public Book save(Book book) {
        store.put(book.getId(), book);
        return book;
    }

    public boolean deleteById(String id) {
        return store.remove(id) != null;
    }

    public void clear() {
        store.clear();
    }
}
