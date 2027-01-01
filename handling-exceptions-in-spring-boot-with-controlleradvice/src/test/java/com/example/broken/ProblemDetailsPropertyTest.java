package com.example.broken;

import com.example.orders.OrdersApplication;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

/** The property adds an unscoped advice, so browsers stop getting error/404.html. */
@SpringBootTest(
        classes = OrdersApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.mvc.problemdetails.enabled=true")
class ProblemDetailsPropertyTest {

    @LocalServerPort
    int port;

    @Test
    void browserGetsJsonForAnUnknownUrl() {
        RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build()
                .get().uri("/typo").accept(MediaType.TEXT_HTML, MediaType.ALL).exchange()
                .expectStatus().isNotFound()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
    }
}
