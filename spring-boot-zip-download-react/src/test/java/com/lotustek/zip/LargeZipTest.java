package com.lotustek.zip;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** Surefire runs the tests with -Xmx128m, so a 200 MB ZIP cannot fit in memory. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class LargeZipTest {

    private static final int MEGABYTE = 1024 * 1024;

    @TempDir
    static Path folder;

    @LocalServerPort
    int port;

    @DynamicPropertySource
    static void useTempFolder(DynamicPropertyRegistry registry) {
        registry.add("reports.folder", folder::toString);
    }

    @Test
    void sends200MegabytesWithA128MegabyteHeap() throws Exception {
        assertThat(Runtime.getRuntime().maxMemory()).isLessThanOrEqualTo(128L * MEGABYTE);

        Random random = new Random(1); // random bytes do not compress
        byte[] chunk = new byte[MEGABYTE];
        try (OutputStream out = Files.newOutputStream(folder.resolve("big.bin"))) {
            for (int i = 0; i < 200; i++) {
                random.nextBytes(chunk);
                out.write(chunk);
            }
        }

        HttpRequest request = HttpRequest.newBuilder(
                URI.create("http://localhost:" + port + "/api/reports/zip?names=big.bin")).build();
        HttpResponse<InputStream> response = HttpClient.newHttpClient().send(request, BodyHandlers.ofInputStream());

        try (InputStream body = response.body()) {
            assertThat(body.transferTo(OutputStream.nullOutputStream())).isGreaterThan(200L * MEGABYTE);
        }
    }
}
