package com.lotustek.zip;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.Random;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** Probes request-timeout: -1. Does a client that stops reading hold a server thread forever? */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = "server.tomcat.connection-timeout=2s")
class ProbeTest {

    @TempDir
    static Path folder;

    @LocalServerPort
    int port;

    @DynamicPropertySource
    static void useTempFolder(DynamicPropertyRegistry registry) {
        registry.add("reports.folder", folder::toString);
    }

    @Test
    void stalledClientLosesItsThreadAfterTheConnectionTimeout() throws Exception {
        byte[] big = new byte[40 * 1024 * 1024];
        new Random(1).nextBytes(big);
        Files.write(folder.resolve("big.bin"), big);

        HttpRequest request = HttpRequest.newBuilder(
                URI.create("http://localhost:" + port + "/api/reports/zip?names=big.bin")).build();
        HttpResponse<InputStream> response = HttpClient.newHttpClient().send(request, BodyHandlers.ofInputStream());

        try (InputStream body = response.body()) {
            body.read(); // one byte, then nothing
            Thread.sleep(1000);
            assertThat(threadsCopyingReports()).isEqualTo(1);

            long deadline = System.nanoTime() + Duration.ofSeconds(15).toNanos();
            while (threadsCopyingReports() > 0 && System.nanoTime() < deadline) {
                Thread.sleep(100);
            }
            assertThat(threadsCopyingReports()).isZero();
        }
    }

    private static long threadsCopyingReports() {
        return Thread.getAllStackTraces().values().stream()
                .filter(stack -> Arrays.stream(stack)
                        .anyMatch(frame -> frame.getClassName().equals(ReportStore.class.getName())))
                .count();
    }
}
