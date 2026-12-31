package com.example.books;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    BookRepository repository;

    @Mock
    PriceClient priceClient;

    @Captor
    ArgumentCaptor<Book> savedBook;

    BookService bookService;

    @BeforeEach
    void setUp() {
        bookService = new BookService(repository, priceClient);
    }

    @Test
    void createBookSavesCleanTitleWithPrice() {
        when(priceClient.priceFor("1984")).thenReturn(new BigDecimal("9.99"));

        bookService.createBook("  1984 ", " George Orwell ");

        verify(repository).save(savedBook.capture());
        assertThat(savedBook.getValue())
                .isEqualTo(new Book(null, "1984", "George Orwell", new BigDecimal("9.99")));
    }

    @Test
    void createBookRejectsDuplicateBeforeAskingForPrice() {
        when(repository.existsByTitle("1984")).thenReturn(true);

        assertThatThrownBy(() -> bookService.createBook("1984", "George Orwell"))
                .isInstanceOf(DuplicateBookException.class)
                .hasMessage("Book already exists: 1984");

        verifyNoInteractions(priceClient);
        verify(repository, never()).save(any());
    }

    @Test
    void getBookThrowsWhenIdIsUnknown() {
        when(repository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getBook(2L))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessage("Book 2 not found");
    }
}
