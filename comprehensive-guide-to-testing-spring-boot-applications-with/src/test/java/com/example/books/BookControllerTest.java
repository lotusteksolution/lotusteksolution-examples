package com.example.books;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    BookService bookService;

    @Test
    void createReturns201WithLocation() {
        when(bookService.createBook("1984", "George Orwell"))
                .thenReturn(new Book(7L, "1984", "George Orwell", new BigDecimal("9.99")));

        assertThat(mvc.post().uri("/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"title": "1984", "author": "George Orwell"}
                        """))
                .hasStatus(HttpStatus.CREATED)
                .hasHeader("Location", "/books/7")
                .bodyJson().extractingPath("$.price").isEqualTo(9.99);
    }

    @Test
    void unknownBookReturns404() {
        when(bookService.getBook(2L)).thenThrow(new BookNotFoundException(2L));

        assertThat(mvc.get().uri("/books/2")).hasStatus(HttpStatus.NOT_FOUND);
    }
}
