package com.example.swaggerdemo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = "spring.security.user.password=test-password")
@ActiveProfiles("dev")
class SwaggerInDevTest {

    @LocalServerPort
    int port;

    RestTestClient client;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    @Test
    void swaggerUiOpensWithoutLogin() {
        client.get().uri("/swagger-ui/index.html").exchange().expectStatus().isOk();
    }

    @Test
    void shortUrlRedirectsToSwaggerUi() {
        client.get().uri("/swagger-ui.html").exchange()
                .expectStatus().is3xxRedirection()
                .expectHeader().valueMatches("Location", ".*/swagger-ui/index\\.html.*");
    }

    @Test
    void docsMatchTheCode() {
        client.get().uri("/v3/api-docs").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.info.title").isEqualTo("Product API")
                .jsonPath("$.paths['/api/products/{id}'].get.responses['404']").exists()
                .jsonPath("$.paths['/api/products'].post.responses['201']").exists()
                .jsonPath("$.paths['/api/products'].post.security[0].basicAuth").exists()
                .jsonPath("$.components.schemas.CreateProductRequest.properties.name.maxLength").isEqualTo(80)
                .jsonPath("$.components.schemas.CreateProductRequest.properties.price.minimum").isEqualTo(0.01);
    }

    @Test
    void readingAProductIsPublic() {
        client.get().uri("/api/products/1").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Laptop");
    }

    @Test
    void createNeedsLogin() {
        client.post().uri("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\": \"Smartphone\", \"price\": 499.99}")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void createWorksWithLogin() {
        client.post().uri("/api/products")
                .headers(headers -> headers.setBasicAuth("user", "test-password"))
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\": \"Smartphone\", \"price\": 499.99}")
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Smartphone");
    }

    @Test
    void invalidProductIsRejected() {
        client.post().uri("/api/products")
                .headers(headers -> headers.setBasicAuth("user", "test-password"))
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\": \"\", \"price\": 0}")
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void unknownProductReturnsTheDocumented404() {
        client.get().uri("/api/products/99").exchange()
                .expectStatus().isNotFound()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.detail").isEqualTo("No product with id 99");
    }
}
