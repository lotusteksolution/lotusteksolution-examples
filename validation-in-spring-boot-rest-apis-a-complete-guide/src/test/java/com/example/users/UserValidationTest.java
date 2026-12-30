package com.example.users;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class UserValidationTest {

    static final String FIVE_BAD_VALUES = """
            {
              "username": "   ",
              "password": "mypassword123",
              "email": "viet@shop",
              "age": 25,
              "address": { "city": "", "zip": "49000" },
              "phones": [""]
            }
            """;

    static final String VALID = """
            {
              "username": "viet123",
              "password": "mypassword123",
              "email": "viet@example.com",
              "age": 25,
              "role": "ADMIN",
              "address": { "city": "Hue", "zip": "49000" },
              "phones": ["0901234567"]
            }
            """;

    @LocalServerPort
    int port;

    RestTestClient client;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    @Test
    void leakyVersionAcceptsAllFiveBadValues() {
        post("/leaky/users", FIVE_BAD_VALUES).expectStatus().isCreated();
    }

    @Test
    void fixedVersionReportsEveryBadValue() {
        post("/api/users", FIVE_BAD_VALUES)
                .expectStatus().isBadRequest()
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody().json("""
                        {
                          "title": "Bad Request",
                          "status": 400,
                          "detail": "Request validation failed",
                          "errors": [
                            { "field": "address.city", "message": "City is required" },
                            { "field": "email", "message": "Email must look like name@example.com" },
                            { "field": "phones[0]", "message": "Phone number cannot be blank" },
                            { "field": "role", "message": "Role is required" },
                            { "field": "username", "message": "Username is required" }
                          ]
                        }
                        """);
    }

    @Test
    void validUserIsCreatedAndPasswordIsNotReturned() {
        post("/api/users", VALID).expectStatus().isCreated();

        client.get().uri("/api/users/viet123").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.username").isEqualTo("viet123")
                .jsonPath("$.password").doesNotExist();
    }

    @Test
    void bulkErrorsPointAtTheBrokenItem() {
        post("/api/users/bulk", "[" + VALID + "," + FIVE_BAD_VALUES + "]")
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(5)
                .jsonPath("$.errors[0].field").isEqualTo("[1].address.city");
    }

    @Test
    void nullItemInBulkListIsRejected() {
        post("/api/users/bulk", "[null]")
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].message").isEqualTo("User cannot be null");
    }

    @Test
    void emptyBulkListIsRejected() {
        post("/api/users/bulk", "[]")
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("requests")
                .jsonPath("$.errors[0].message").isEqualTo("Send at least one user");
    }

    @Test
    void badPathVariableIs400WithoutClassLevelValidated() {
        client.get().uri("/api/users/vi").exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("username");
    }

    @Test
    void badPathVariableIs500WithClassLevelValidated() {
        client.get().uri("/leaky/users/vi").exchange()
                .expectStatus().isEqualTo(500);
    }

    @Test
    void missingPrimitiveAgeHidesTheFieldName() {
        String noAge = VALID.replace("\"age\": 25,", "");

        String leaky = post("/leaky/users", noAge)
                .expectStatus().isBadRequest()
                .expectBody(String.class).returnResult().getResponseBody();
        assertThat(leaky).contains("Failed to read request").doesNotContain("age\"");

        post("/api/users", noAge)
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors[0].message").isEqualTo("Age is required");
    }

    private RestTestClient.ResponseSpec post(String uri, String json) {
        return client.post().uri(uri).contentType(MediaType.APPLICATION_JSON).body(json).exchange();
    }
}
