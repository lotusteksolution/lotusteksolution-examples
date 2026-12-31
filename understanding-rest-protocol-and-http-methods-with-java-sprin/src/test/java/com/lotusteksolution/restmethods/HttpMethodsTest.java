package com.lotusteksolution.restmethods;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class HttpMethodsTest {

    private static final String ANN = """
            {"name": "Ann", "email": "ann@example.com", "phone": "555-0100"}""";
    private static final MediaType MERGE_PATCH = MediaType.valueOf("application/merge-patch+json");

    @Autowired
    RestTestClient client;

    @Autowired
    UserStore users;

    @BeforeEach
    void emptyStore() {
        users.findAll().forEach(user -> users.delete(user.id()));
    }

    @Test
    void postReturns201AndTheLocationOfTheNewUser() {
        User ann = post(ANN, null);

        client.get().uri("/users/" + ann.id()).exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals("ETag", "\"1\"")
                .expectBody(User.class).isEqualTo(ann);
    }

    @Test
    void retriedPostCreatesADuplicate() {
        post(ANN, null);
        post(ANN, null);

        assertThat(users.findAll()).hasSize(2);
    }

    @Test
    void retriedPostWithTheSameKeyCreatesOneUser() {
        String key = UUID.randomUUID().toString();

        User first = post(ANN, key);
        User retry = post(ANN, key);

        assertThat(retry).isEqualTo(first);
        assertThat(users.findAll()).hasSize(1);
    }

    @Test
    void twentyParallelPostsWithTheSameKeyCreateOneUser() {
        String key = UUID.randomUUID().toString();

        Set<Long> ids = IntStream.range(0, 20).parallel()
                .mapToObj(i -> post(ANN, key).id())
                .collect(Collectors.toSet());

        assertThat(ids).hasSize(1);
        assertThat(users.findAll()).hasSize(1);
    }

    @Test
    void sameKeyWithAnotherBodyIsRejected() {
        String key = UUID.randomUUID().toString();
        post(ANN, key);

        client.post().uri("/users")
                .header("Idempotency-Key", key)
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"name": "Bob", "email": "bob@example.com"}""")
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
    }

    @Test
    void putErasesTheFieldsYouLeaveOut() {
        long id = post(ANN, null).id();

        User updated = client.put().uri("/users/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"name": "Ann Lee", "email": "ann@example.com"}""")
                .exchange()
                .expectStatus().isOk()
                .expectBody(User.class).returnResult().getResponseBody();

        assertThat(updated.name()).isEqualTo("Ann Lee");
        assertThat(updated.phone()).isNull();
    }

    @Test
    void patchKeepsMissingFieldsAndClearsNullOnes() {
        long id = post(ANN, null).id();

        User renamed = patch(id, """
                {"name": "Ann Lee"}""");
        assertThat(renamed.phone()).isEqualTo("555-0100");

        User cleared = patch(id, """
                {"phone": null}""");
        assertThat(cleared.name()).isEqualTo("Ann Lee");
        assertThat(cleared.phone()).isNull();
    }

    @Test
    void patchRejectsBadChanges() {
        long id = post(ANN, null).id();

        for (String body : List.of("{\"id\": \"99\"}", "{\"name\": null}", "{\"email\": \"nope\"}")) {
            client.patch().uri("/users/" + id).contentType(MERGE_PATCH).body(body).exchange()
                    .expectStatus().isBadRequest();
        }

        client.patch().uri("/users/" + id).contentType(MediaType.APPLICATION_JSON).body("{}").exchange()
                .expectStatus().isEqualTo(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    void staleIfMatchStopsALostUpdate() {
        long id = post(ANN, null).id();
        patch(id, """
                {"phone": "555-0199"}""");

        client.put().uri("/users/" + id)
                .header("If-Match", "\"1\"")
                .contentType(MediaType.APPLICATION_JSON)
                .body(ANN)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.PRECONDITION_FAILED);

        assertThat(users.findById(id).orElseThrow().phone()).isEqualTo("555-0199");
    }

    @Test
    void secondDeleteReturns404ButTheUserIsStillGone() {
        long id = post(ANN, null).id();

        client.delete().uri("/users/" + id).exchange().expectStatus().isNoContent();
        client.delete().uri("/users/" + id).exchange().expectStatus().isNotFound();

        assertThat(users.findById(id)).isEmpty();
    }

    @Test
    void queryReadsWithABody() {
        post(ANN, null);
        post("""
                {"name": "Bob", "email": "bob@example.org"}""", null);

        client.method(HttpMethod.QUERY).uri("/users/search")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("emailDomain", "example.org"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].name").isEqualTo("Bob");
    }

    @Test
    void springAnswersHeadOptionsAndWrongMethods() {
        long id = post(ANN, null).id();

        client.head().uri("/users/" + id).exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals("ETag", "\"1\"")
                .expectBody().isEmpty();

        HttpHeaders options = client.options().uri("/users/" + id).exchange()
                .expectStatus().isOk()
                .returnResult(Void.class).getResponseHeaders();
        assertThat(options.getAllow()).containsExactlyInAnyOrder(HttpMethod.GET, HttpMethod.HEAD,
                HttpMethod.PUT, HttpMethod.PATCH, HttpMethod.DELETE, HttpMethod.OPTIONS);

        client.delete().uri("/users").exchange()
                .expectStatus().isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
    }

    @Test
    void unchangedGetReturns304() {
        long id = post(ANN, null).id();

        client.get().uri("/users/" + id).header("If-None-Match", "\"1\"").exchange()
                .expectStatus().isNotModified();
    }

    private User post(String body, String key) {
        var result = client.post().uri("/users")
                .headers(headers -> {
                    if (key != null) {
                        headers.set("Idempotency-Key", key);
                    }
                })
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(User.class).returnResult();
        User user = result.getResponseBody();
        assertThat(result.getResponseHeaders().getLocation()).hasPath("/users/" + user.id());
        return user;
    }

    private User patch(long id, String body) {
        return client.patch().uri("/users/" + id)
                .contentType(MERGE_PATCH)
                .body(body)
                .exchange()
                .expectStatus().isOk()
                .expectBody(User.class).returnResult().getResponseBody();
    }
}
