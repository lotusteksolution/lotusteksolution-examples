package com.example.books;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

@Service
public class BookService {

    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final Map<String, Long> idsByIsbn = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public Book get(Long id) {
        Book book = books.get(id);
        if (book == null) {
            throw new BookNotFoundException(id);
        }
        return book;
    }

    public Book create(CreateBookRequest request) {
        long id = nextId.getAndIncrement();
        if (idsByIsbn.putIfAbsent(request.isbn(), id) != null) {
            throw new DuplicateIsbnException(request.isbn());
        }
        Book book = new Book(id, request.isbn(), request.title(), request.author());
        books.put(id, book);
        return book;
    }

    public void delete(Long id) {
        Book removed = books.remove(id);
        if (removed == null) {
            throw new BookNotFoundException(id);
        }
        idsByIsbn.remove(removed.isbn());
    }
}
