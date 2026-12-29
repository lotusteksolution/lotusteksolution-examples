package com.example.retry;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

/** Runs the whole app with its default retry settings against its own flaky carrier endpoint. */
@SpringBootTest(webEnvironment = WebEnvironment.DEFINED_PORT, properties = {
        "server.port=18080",
        "carrier.base-url=http://localhost:18080"
})
class EndToEndTest {

    @Test
    void theCallerNeverSeesTheTwoFailures() {
        String body = RestClient.create("http://localhost:18080")
                .get().uri("/shipping/10001").retrieve().body(String.class);

        System.out.println("RESPONSE " + body);
        assertThat(body).contains("4.50").contains("\"estimated\":false");
    }
}
