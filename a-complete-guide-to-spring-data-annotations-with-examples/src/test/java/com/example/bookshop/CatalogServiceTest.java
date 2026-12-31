package com.example.bookshop;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import com.example.bookshop.Book.Status;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** No @Transactional here on purpose: a test transaction would hide the readOnly trap. */
@SpringBootTest
class CatalogServiceTest {

    @Autowired CatalogService catalog;
    @Autowired AuthorRepository authors;
    @Autowired BookRepository books;

    Long bookId;

    @BeforeEach
    void saveOneBook() {
        Author author = new Author("Ann", "ann@example.com");
        author.addBook(new Book("Old Title", new BigDecimal("10.00"), Status.DRAFT));
        bookId = authors.save(author).getBooks().get(0).getId();
    }

    @AfterEach
    void cleanUp() {
        authors.deleteAll();
    }

    @Test
    void readOnlyTransactionDropsTheChangeWithoutAnError() {
        catalog.renameAndLoseIt(bookId, "New Title");

        assertThat(books.findById(bookId).orElseThrow().getTitle()).isEqualTo("Old Title");
    }

    @Test
    void plainTransactionSavesTheChange() {
        catalog.rename(bookId, "New Title");

        assertThat(books.findById(bookId).orElseThrow().getTitle()).isEqualTo("New Title");
    }
}
