package com.example.swaggerdemo;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class SwaggerOffByDefaultTest {

    @LocalServerPort
    int port;

    @ParameterizedTest
    @ValueSource(strings = {
            "/swagger-ui.html", "/swagger-ui/index.html", "/v3/api-docs", "/v3/api-docs.yaml"
    })
    void docsAreGoneWithoutTheDevProfile(String path) {
        RestTestClient client = RestTestClient.bindToServer()
                .baseUrl("http://localhost:" + port).build();

        client.get().uri(path).exchange().expectStatus().isNotFound();
        client.get().uri("/api/products/1").exchange().expectStatus().isOk();
    }
}
