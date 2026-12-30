package com.example.naive;

import java.util.stream.Stream;

import org.junit.jupiter.params.provider.Arguments;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

/** Seven wrong requests and the status each one should get. Both test classes send the same list. */
public class ClientMistakes {

    public static Stream<Arguments> all() {
        return Stream.of(
                arguments("unknown URL", get("/api/nope"), 404),
                arguments("wrong HTTP method", request(HttpMethod.PUT, "/api/books/1").with(user("ann")), 405),
                arguments("id is not a number", get("/api/books/abc"), 400),
                arguments("broken JSON", json("{\"title\": "), 400),
                arguments("blank title", json("""
                        {"isbn": "9780134685991", "title": "", "author": "Joshua Bloch"}"""), 400),
                arguments("wrong content type", post("/api/books").with(user("ann"))
                        .contentType(MediaType.TEXT_PLAIN).content("hello"), 415),
                arguments("not an admin", delete("/api/books/1").with(user("ann")), 403));
    }

    private static MockHttpServletRequestBuilder json(String body) {
        return post("/api/books").with(user("ann")).contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
