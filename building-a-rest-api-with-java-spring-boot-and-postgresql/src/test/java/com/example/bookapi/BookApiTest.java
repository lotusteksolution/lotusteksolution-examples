package com.example.bookapi;

import com.example.bookapi.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(EmbeddedDatabase.class)
class BookApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    BookRepository books;

    @BeforeEach
    void emptyTable() {
        books.deleteAll();
    }

    @Test
    void createReadUpdateDelete() throws Exception {
        String url = create("Clean Code", "9780132350884");

        mvc.perform(get(url)).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clean Code"));

        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON)
                        .content(json("Clean Code, 2nd ed.", "9780132350884")))
                .andExpect(status().isOk());
        mvc.perform(get(url)).andExpect(jsonPath("$.title").value("Clean Code, 2nd ed."));

        mvc.perform(delete(url)).andExpect(status().isNoContent());
        mvc.perform(get(url)).andExpect(status().isNotFound());
    }

    @Test
    void missingBookIs404ForEveryMethod() throws Exception {
        mvc.perform(get("/api/books/999999")).andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("No book with id 999999"));
        mvc.perform(put("/api/books/999999").contentType(MediaType.APPLICATION_JSON)
                .content(json("Any", "9780132350884"))).andExpect(status().isNotFound());
        mvc.perform(delete("/api/books/999999")).andExpect(status().isNotFound());
    }

    @Test
    void invalidBodyIs400AndNamesTheFields() throws Exception {
        postBook(json("", "123")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").value("must not be blank"))
                .andExpect(jsonPath("$.errors.isbn").value("must be 13 digits"));
        postBook("{ not json").andExpect(status().isBadRequest());
        mvc.perform(get("/api/books/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void duplicateIsbnIs409OnCreateAndUpdate() throws Exception {
        create("Clean Code", "9780132350884");
        String other = create("Effective Java", "9780134685991");

        postBook(json("Copy", "9780132350884")).andExpect(status().isConflict())
                .andExpect(content().json("""
                        {
                          "status": 409,
                          "title": "Conflict",
                          "detail": "A book with this ISBN already exists"
                        }
                        """, JsonCompareMode.STRICT));
        mvc.perform(put(other).contentType(MediaType.APPLICATION_JSON)
                .content(json("Effective Java", "9780132350884"))).andExpect(status().isConflict());
    }

    @Test
    void eightClientsPostTheSameIsbnAndOnlyOneWins() throws Exception {
        int clients = 8;
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(clients);
        try {
            Callable<Integer> client = () -> {
                start.await();
                return postBook(json("Clean Code", "9780132350884")).andReturn().getResponse().getStatus();
            };
            List<Future<Integer>> calls = new ArrayList<>();
            for (int i = 0; i < clients; i++) {
                calls.add(pool.submit(client));
            }
            start.countDown();

            List<Integer> statuses = new ArrayList<>();
            for (Future<Integer> call : calls) {
                statuses.add(call.get());
            }
            assertThat(statuses).containsOnly(201, 409).containsOnlyOnce(201);
            assertThat(books.count()).isEqualTo(1);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void listIsPagedSortedAndCapped() throws Exception {
        create("B", "9780000000002");
        create("A", "9780000000001");
        create("C", "9780000000003");

        mvc.perform(get("/api/books?size=2&sort=title")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("A"))
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.page.totalElements").value(3))
                .andExpect(jsonPath("$.page.totalPages").value(2));
        mvc.perform(get("/api/books?size=1000000")).andExpect(jsonPath("$.page.size").value(100));
    }

    @Test
    void unknownSortFieldIs400() throws Exception {
        mvc.perform(get("/api/books?sort=price")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Cannot sort by 'price'"));
    }

    @Test
    void openApiDocsListTheEndpoints() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/books/{id}'].put").exists());
        mvc.perform(get("/swagger-ui.html")).andExpect(status().is3xxRedirection());
    }

    private String create(String title, String isbn) throws Exception {
        return postBook(json(title, isbn)).andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getHeader("Location");
    }

    private ResultActions postBook(String body) throws Exception {
        return mvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String json(String title, String isbn) {
        return """
                {"title": "%s", "author": "Some Author", "isbn": "%s", "language": "en"}
                """.formatted(title, isbn);
    }
}
