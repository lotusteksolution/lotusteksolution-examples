package com.lotustek.zip;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
import java.util.zip.ZipException;
import java.util.zip.ZipFile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** What Tomcat's default 30 second limit does to a slow download, sped up to 1 second. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = "spring.mvc.async.request-timeout=1s")
class AsyncTimeoutTest {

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
    void slowDownloadEndsWith200AndACorruptZip() throws Exception {
        byte[] big = new byte[60 * MEGABYTE];
        new Random(1).nextBytes(big);
        Files.write(folder.resolve("big.bin"), big);

        HttpRequest request = HttpRequest.newBuilder(
                URI.create("http://localhost:" + port + "/api/reports/zip?names=big.bin")).build();
        HttpResponse<InputStream> response = HttpClient.newHttpClient().send(request, BodyHandlers.ofInputStream());

        Path saved = folder.resolve("saved.zip");
        try (InputStream in = response.body(); OutputStream out = Files.newOutputStream(saved)) {
            for (byte[] part; (part = in.readNBytes(MEGABYTE)).length > 0; ) {
                out.write(part);
                Thread.sleep(100); // a slow connection
            }
        } // no exception: to the client this looks like a finished download

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(Files.size(saved)).isLessThan(big.length);
        assertThatThrownBy(() -> new ZipFile(saved.toFile())).isInstanceOf(ZipException.class);
    }
}
