package com.example.naive;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.client.RestTestClient;

/** Proves what the usual tutorial controller really sends over HTTP. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class NaiveProductControllerTest {

    @LocalServerPort
    int port;

    RestTestClient client;

    @BeforeEach
    void connect() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    @Test
    void unknownIdIs200WithAnEmptyBody() {
        client.get().uri("/naive/products/99").exchange()
                .expectStatus().isOk()
                .expectBody().isEmpty();
    }

    @Test
    void deletingNothingClaimsSuccess() {
        client.delete().uri("/naive/products/99").exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .isEqualTo("Product with ID 99 deleted successfully.");
    }

    @Test
    void postOverwritesAnExistingProduct() {
        client.post().uri("/naive/products").contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"id": 1, "name": "Tablet", "price": 450.00}
                        """)
                .exchange().expectStatus().isOk();

        client.get().uri("/naive/products/1").exchange()
                .expectBody().jsonPath("$.name").isEqualTo("Tablet");
    }

    @Test
    void putStoresAProductUnderTheWrongId() {
        client.put().uri("/naive/products/2").contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"id": 1, "name": "Phone Pro", "price": 950.00}
                        """)
                .exchange().expectStatus().isOk();

        client.get().uri("/naive/products/2").exchange()
                .expectBody().jsonPath("$.id").isEqualTo(1);
    }

    @Test
    void optionalPrimitiveIs500WhenTheParameterIsMissing() {
        client.get().uri("/naive/products/filter").exchange().expectStatus().isEqualTo(500);
        client.get().uri("/naive/products/filter?minPrice=1000").exchange().expectStatus().isOk();
    }

    @Test
    void optionalBooleanQuietlyBecomesFalse() {
        client.get().uri("/naive/products/flag").exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("inStock=false");
    }

    @Test
    void controllerWithoutResponseBodyLooksForAView() {
        client.get().uri("/naive/view").exchange().expectStatus().isNotFound();
        client.get().uri("/naive/json").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.name").isEqualTo("Laptop");
    }
}
