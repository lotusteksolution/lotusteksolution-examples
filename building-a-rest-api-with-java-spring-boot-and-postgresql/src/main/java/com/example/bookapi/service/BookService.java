package com.example.bookapi.service;

import com.example.bookapi.dto.BookRequest;
import com.example.bookapi.dto.BookResponse;
import com.example.bookapi.entity.Book;
import com.example.bookapi.exception.BookNotFoundException;
import com.example.bookapi.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository books;

    public BookService(BookRepository books) {
        this.books = books;
    }

    public Page<BookResponse> list(Pageable pageable) {
        return books.findAll(pageable).map(BookResponse::from);
    }

    public BookResponse get(Long id) {
        return BookResponse.from(find(id));
    }

    @Transactional
    public BookResponse create(BookRequest request) {
        Book book = new Book(request.title(), request.author(), request.isbn(), request.language());
        return BookResponse.from(books.save(book));
    }

    @Transactional
    public BookResponse update(Long id, BookRequest request) {
        Book book = find(id);
        book.change(request.title(), request.author(), request.isbn(), request.language());
        return BookResponse.from(book);
    }

    @Transactional
    public void delete(Long id) {
        books.delete(find(id));
    }

    private Book find(Long id) {
        return books.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }
}
