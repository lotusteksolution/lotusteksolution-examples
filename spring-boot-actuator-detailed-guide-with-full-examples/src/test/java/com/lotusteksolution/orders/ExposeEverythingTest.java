package com.lotusteksolution.orders;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = "management.endpoints.web.exposure.include=*")
class ExposeEverythingTest {

    @LocalServerPort
    int port;

    @Test
    void envMasksTheSecret() {
        ops().get().uri("/actuator/env/orders.supplier-api-key").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.property.value").isEqualTo("******");
    }

    @Test
    void heapDumpAndShutdownStayOff() {
        assertThat(links()).contains("env", "beans").doesNotContain("heapdump", "shutdown");
    }

    @Nested
    @TestPropertySource(properties = "management.endpoints.access.default=read-only")
    class WithReadOnlyDefault {

        @Autowired
        Environment environment;

        @Test
        void heapDumpIsBackAndHoldsTheSecretInPlainText(@TempDir Path dir) throws Exception {
            assertThat(links()).contains("heapdump");

            HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/actuator/heapdump"))
                    .header("Authorization", "Basic " + HttpHeaders.encodeBasicAuth("ops", "local-only", null))
                    .build();
            HttpResponse<Path> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofFile(dir.resolve("heap.hprof")));
            assertThat(response.statusCode()).isEqualTo(200);

            // ISO_8859_1 maps bytes to chars one to one, so this is a plain search in the file
            String dump = Files.readString(response.body(), StandardCharsets.ISO_8859_1);
            assertThat(dump.contains(environment.getProperty("orders.supplier-api-key"))).isTrue();
        }
    }

    @Nested
    @TestPropertySource(properties = "management.endpoints.access.max-permitted=read-only")
    class WithReadOnlyLimit {

        @Test
        void heapDumpStaysOffAndWritesAreRefused() {
            assertThat(links()).contains("loggers").doesNotContain("heapdump", "shutdown");

            ops().post().uri("/actuator/loggers/com.lotusteksolution.orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("configuredLevel", "DEBUG"))
                    .exchange()
                    .expectStatus().isEqualTo(405);
        }
    }

    private String links() {
        return ops().get().uri("/actuator").exchange()
                .expectStatus().isOk()
                .expectBody(String.class).returnResult().getResponseBody();
    }

    private RestTestClient ops() {
        return RestTestClient.bindToServer().baseUrl("http://localhost:" + port)
                .defaultHeaders(headers -> headers.setBasicAuth("ops", "local-only")).build();
    }
}
