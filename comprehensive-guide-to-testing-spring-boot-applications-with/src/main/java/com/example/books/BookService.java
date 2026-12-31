package com.example.books;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

@Service
public class BookService {

    private final BookRepository repository;
    private final PriceClient priceClient;

    public BookService(BookRepository repository, PriceClient priceClient) {
        this.repository = repository;
        this.priceClient = priceClient;
    }

    public Book createBook(String title, String author) {
        String cleanTitle = title.strip();
        if (repository.existsByTitle(cleanTitle)) {
            throw new DuplicateBookException(cleanTitle);
        }
        BigDecimal price = priceClient.priceFor(cleanTitle);
        return repository.save(new Book(null, cleanTitle, author.strip(), price));
    }

    public Book getBook(Long id) {
        return repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }
}
