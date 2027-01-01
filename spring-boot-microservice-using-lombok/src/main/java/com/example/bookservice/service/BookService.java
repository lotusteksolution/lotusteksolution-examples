package com.example.bookservice.service;

import com.example.bookservice.dto.CreateBookRequest;
import com.example.bookservice.dto.UpdateBookRequest;
import com.example.bookservice.model.Book;
import com.example.bookservice.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookService {

    private final BookRepository bookRepository;

    @Value("${bookservice.catalog-prefix:BK}")
    private final String catalogPrefix;

    private final AtomicLong sequence = new AtomicLong(1);

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Book getBook(String id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Book not found: " + id));
    }

    public Book addBook(CreateBookRequest request) {
        String id = catalogPrefix + "-" + sequence.getAndIncrement();
        Book book = Book.builder()
                .id(id)
                .title(request.title().trim())
                .author(request.author().trim())
                .build();
        Book saved = bookRepository.save(book);
        log.info("Created book {} by {}", saved.getId(), saved.getAuthor());
        return saved;
    }

    public Book updateBook(String id, UpdateBookRequest request) {
        Book existing = getBook(id);
        Book.BookBuilder updated = existing.toBuilder();
        if (request.title() != null && !request.title().isBlank()) {
            updated.title(request.title().trim());
        }
        if (request.author() != null && !request.author().isBlank()) {
            updated.author(request.author().trim());
        }
        if (request.available() != null) {
            updated.available(request.available());
        }
        Book saved = bookRepository.save(updated.build());
        log.info("Updated book {} (available={})", saved.getId(), saved.isAvailable());
        return saved;
    }

    public void deleteBook(String id) {
        if (!bookRepository.deleteById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found: " + id);
        }
        log.info("Deleted book {}", id);
    }
}
