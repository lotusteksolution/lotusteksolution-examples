package com.example.bookservice.service;

import com.example.bookservice.dto.CreateBookRequest;
import com.example.bookservice.dto.UpdateBookRequest;
import com.example.bookservice.model.Book;
import com.example.bookservice.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BookServiceTest {

    private BookRepository repository;
    private BookService service;

    @BeforeEach
    void setUp() {
        repository = new BookRepository();
        // Direct instantiation using Lombok's generated @RequiredArgsConstructor
        service = new BookService(repository, "LIB");
    }

    @Test
    void addBookUsesCatalogPrefixAndBuilderDefaults() {
        Book saved = service.addBook(new CreateBookRequest("  Effective Java  ", "Joshua Bloch"));

        assertThat(saved.getId()).isEqualTo("LIB-1");
        assertThat(saved.getTitle()).isEqualTo("Effective Java");
        assertThat(saved.getAuthor()).isEqualTo("Joshua Bloch");
        assertThat(saved.isAvailable()).isTrue();
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void updateBookPreservesUnchangedFieldsAndIdEquality() {
        Book original = service.addBook(new CreateBookRequest("Java Concurrency", "Brian Goetz"));

        Book updated = service.updateBook(original.getId(), new UpdateBookRequest(null, null, false));

        assertThat(updated.getTitle()).isEqualTo("Java Concurrency");
        assertThat(updated.isAvailable()).isFalse();
        assertThat(updated.getCreatedAt()).isEqualTo(original.getCreatedAt());
        // @EqualsAndHashCode(onlyExplicitlyIncluded = true) matches by ID only
        assertThat(updated).isEqualTo(original);
    }

    @Test
    void getMissingBookThrowsNotFound() {
        assertThatThrownBy(() -> service.getBook("LIB-999"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404 NOT_FOUND");
    }

    @Test
    void deleteRemovesBookFromCatalog() {
        Book book = service.addBook(new CreateBookRequest("Clean Code", "Robert C. Martin"));
        service.deleteBook(book.getId());

        List<Book> remaining = service.getAllBooks();
        assertThat(remaining).isEmpty();
    }
}
