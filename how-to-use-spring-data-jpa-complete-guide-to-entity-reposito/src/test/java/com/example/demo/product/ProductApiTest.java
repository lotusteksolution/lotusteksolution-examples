package com.example.demo.product;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class ProductApiTest {

    @Autowired
    MockMvcTester mvc;

    @Autowired
    ProductRepository products;

    @Autowired
    ProductService service;

    @BeforeEach
    void emptyTable() {
        products.deleteAll();
    }

    @Test
    void postWithAnExistingIdCreatesANewRow() {
        Long lampId = products.save(new Product("Desk lamp", new BigDecimal("19.90"), null)).getId();

        assertThat(mvc.post().uri("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"id": %d, "name": "Chair", "price": 49.50}
                        """.formatted(lampId)))
                .hasStatus(201);

        assertThat(products.count()).isEqualTo(2);
        assertThat(products.findById(lampId).orElseThrow().getName()).isEqualTo("Desk lamp");
    }

    @Test
    void badInputIsA400NotADatabaseError() {
        assertThat(mvc.post().uri("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "Chair"}
                        """))
                .hasStatus(400);
        assertThat(products.count()).isZero();
    }

    @Test
    void changePriceIsSavedWithoutCallingSave() {
        Long id = products.save(new Product("Desk lamp", new BigDecimal("19.90"), null)).getId();

        service.changePrice(id, new BigDecimal("15.00"));

        assertThat(products.findById(id).orElseThrow().getPrice())
                .isEqualTo(new BigDecimal("15.00"));
    }

    @Test
    void findAndSearch() {
        Long id = products.save(new Product("Desk lamp", new BigDecimal("19.90"), null)).getId();

        assertThat(mvc.get().uri("/products/{id}", id)).hasStatusOk();
        assertThat(mvc.get().uri("/products/{id}", id + 1000)).hasStatus(404);
        assertThat(mvc.get().uri("/products?name=LAMP")).hasStatusOk()
                .bodyJson().extractingPath("$[0].name").isEqualTo("Desk lamp");
    }
}
