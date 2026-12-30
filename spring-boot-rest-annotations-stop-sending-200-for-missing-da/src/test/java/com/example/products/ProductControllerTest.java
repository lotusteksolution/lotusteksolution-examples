package com.example.products;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class ProductControllerTest {

    @LocalServerPort
    int port;

    RestTestClient client;

    @BeforeEach
    void connect() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    @Test
    void unknownIdIs404() {
        client.get().uri("/api/products/99").exchange().expectStatus().isNotFound();
        client.delete().uri("/api/products/99").exchange().expectStatus().isNotFound();
        client.put().uri("/api/products/99")
                .body(new ProductRequest("Ghost", BigDecimal.ONE))
                .exchange().expectStatus().isNotFound();
    }

    @Test
    void queryParametersAreOptional() {
        client.get().uri("/api/products").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.length()").isEqualTo(2);
        client.get().uri("/api/products?minPrice=1000").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].name").isEqualTo("Laptop");
        client.get().uri("/api/products?name=phone").exchange()
                .expectBody().jsonPath("$[0].id").isEqualTo(2);
    }

    @Test
    void createReturns201WithLocationAndIgnoresClientId() {
        client.post().uri("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"id": 1, "name": "Tablet", "price": 450.00}
                        """)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().location("http://localhost:" + port + "/api/products/3")
                .expectBody().jsonPath("$.id").isEqualTo(3);

        client.get().uri("/api/products/1").exchange()
                .expectBody().jsonPath("$.name").isEqualTo("Laptop");
    }

    @Test
    void updateKeepsTheIdFromThePath() {
        client.put().uri("/api/products/2")
                .body(new ProductRequest("Phone Pro", new BigDecimal("950.00")))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(2)
                .jsonPath("$.name").isEqualTo("Phone Pro");
    }

    @Test
    void deleteReturns204ThenTheProductIsGone() {
        client.delete().uri("/api/products/1").exchange().expectStatus().isNoContent();
        client.get().uri("/api/products/1").exchange().expectStatus().isNotFound();
    }

    @Test
    void springRejectsBadRequestsBeforeYourCodeRuns() {
        client.get().uri("/api/products/abc").exchange().expectStatus().isBadRequest();
        client.get().uri("/api/products?minPrice=cheap").exchange().expectStatus().isBadRequest();
        client.patch().uri("/api/products/1").exchange().expectStatus().isEqualTo(405);
        client.post().uri("/api/products").contentType(MediaType.TEXT_PLAIN).body("Tablet")
                .exchange().expectStatus().isEqualTo(415);
        client.post().uri("/api/products").contentType(MediaType.APPLICATION_JSON)
                .exchange().expectStatus().isBadRequest();
    }

    @Test
    void missingPriceIs400() {
        client.post().uri("/api/products").contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"name": "Tablet"}
                        """)
                .exchange().expectStatus().isBadRequest();
    }

    @Test
    void trailingSlashIsADifferentUrl() {
        client.get().uri("/api/products/").exchange().expectStatus().isNotFound();
    }
}
