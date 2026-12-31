package com.example.books;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Runs a weak and a strong check against a service that is broken on purpose. */
@ExtendWith(MockitoExtension.class)
class FakePassTest {

    /** Three bugs: no strip(), no duplicate check, no price. */
    static class BrokenBookService extends BookService {

        private final BookRepository repository;

        BrokenBookService(BookRepository repository) {
            super(repository, title -> null);
            this.repository = repository;
        }

        @Override
        public Book createBook(String title, String author) {
            return repository.save(new Book(null, title, author, null));
        }
    }

    @Mock
    BookRepository repository;

    @Test
    void weakTestPassesOnBrokenCode() {
        BookService bookService = new BrokenBookService(repository);
        Book book = new Book(1L, "1984", "George Orwell", null);
        when(repository.save(any())).thenReturn(book);

        Book result = bookService.createBook("  1984 ", "George Orwell");

        assertThat(result.title()).isEqualTo("1984");
        verify(repository).save(any());
    }

    @Test
    void captorCatchesTheSameBug() {
        BookService bookService = new BrokenBookService(repository);

        bookService.createBook("  1984 ", "George Orwell");

        ArgumentCaptor<Book> savedBook = ArgumentCaptor.forClass(Book.class);
        verify(repository).save(savedBook.capture());
        assertThatThrownBy(() -> assertThat(savedBook.getValue().title()).isEqualTo("1984"))
                .isInstanceOf(AssertionError.class);
    }
}
