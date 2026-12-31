package com.lotusteksolution.users;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/** Real server on purpose: MockMvc never makes the second trip to /error. */
class ErrorDispatchTest {

    /** The same app, but without ApiErrorHandler. */
    @EnableAutoConfiguration
    @Import({BeforeSecurityConfig.class, SecurityConfig.class, DemoAccounts.class,
            UserController.class, UserService.class})
    static class AppWithoutErrorHandler {
    }

    @Nested
    @SpringBootTest(classes = AppWithoutErrorHandler.class, webEnvironment = WebEnvironment.RANDOM_PORT)
    @ActiveProfiles("before")
    class Before {

        @LocalServerPort
        int port;

        @Test
        void badSignupLooksLikeALoginProblem() throws Exception {
            assertThat(postBadSignup(port)).isEqualTo(401);
        }
    }

    @Nested
    @SpringBootTest(classes = AppWithoutErrorHandler.class, webEnvironment = WebEnvironment.RANDOM_PORT)
    class After {

        @LocalServerPort
        int port;

        @Test
        void badSignupIsABadRequest() throws Exception {
            assertThat(postBadSignup(port)).isEqualTo(400);
        }
    }

    static int postBadSignup(int port) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/signup"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("""
                        {"name": "", "email": "nope"}"""))
                .build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString()).statusCode();
    }
}
