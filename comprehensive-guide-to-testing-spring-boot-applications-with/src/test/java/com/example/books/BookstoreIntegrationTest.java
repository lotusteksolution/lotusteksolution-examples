package com.example.books;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@SpringBootTest
@AutoConfigureMockMvc
class BookstoreIntegrationTest {

    @Autowired
    MockMvcTester mvc;

    @Autowired
    BookRepository repository;

    @MockitoBean
    PriceClient priceClient;

    @BeforeEach
    void cleanUp() {
        repository.deleteAll();
    }

    @Test
    void createdBookCanBeFetched() {
        when(priceClient.priceFor("Clean Code")).thenReturn(new BigDecimal("31.50"));

        MvcTestResult created = postBook("  Clean Code ");
        assertThat(created).hasStatus(HttpStatus.CREATED);

        String location = created.getResponse().getHeader("Location");
        assertThat(mvc.get().uri(location))
                .hasStatusOk()
                .bodyJson().extractingPath("$.title").isEqualTo("Clean Code");
    }

    @Test
    void sameTitleTwiceReturns409() {
        when(priceClient.priceFor("Clean Code")).thenReturn(new BigDecimal("31.50"));

        assertThat(postBook("Clean Code")).hasStatus(HttpStatus.CREATED);
        assertThat(postBook("clean code")).hasStatus(HttpStatus.CONFLICT);
    }

    private MvcTestResult postBook(String title) {
        return mvc.post().uri("/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"title": "%s", "author": "Robert C. Martin"}
                        """.formatted(title))
                .exchange();
    }
}
