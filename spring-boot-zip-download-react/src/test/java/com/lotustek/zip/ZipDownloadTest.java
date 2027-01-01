package com.lotustek.zip;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

/** Real Tomcat, real HTTP: MockMvc cannot show a connection that breaks halfway. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ZipDownloadTest {

    @LocalServerPort
    int port;

    @MockitoSpyBean
    ReportStore store;

    private final HttpClient client = HttpClient.newHttpClient();

    private HttpRequest get(String query) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/reports/zip" + query))
                .header("Origin", "http://localhost:5173")
                .build();
    }

    @Test
    void zipHoldsEveryRequestedFile() throws Exception {
        HttpResponse<byte[]> response = client.send(
                get("?names=january-sales.csv,march-sales.csv"), BodyHandlers.ofByteArray());

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Content-Type")).contains("application/zip");

        Map<String, String> files = unzip(response.body());
        assertThat(files).containsOnlyKeys("january-sales.csv", "march-sales.csv");
        assertThat(files.get("january-sales.csv")).contains("latte,655");
    }

    @Test
    void reactIsAllowedToReadTheFileName() throws Exception {
        HttpResponse<byte[]> response = client.send(get("?names=march-sales.csv"), BodyHandlers.ofByteArray());

        assertThat(response.headers().firstValue("Access-Control-Expose-Headers")).contains("Content-Disposition");
        String disposition = response.headers().firstValue("Content-Disposition").orElseThrow();
        assertThat(disposition).isEqualTo(
                "attachment; filename=\"cafe-reports.zip\"; filename*=UTF-8''caf%C3%A9-reports.zip");
    }

    @Test
    void unknownFileIsA404WithAReasonNotABrokenZip() throws Exception {
        HttpResponse<String> response = client.send(
                get("?names=january-sales.csv,..%2Fpom.xml"), BodyHandlers.ofString());

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.body()).contains("No such report: ../pom.xml");
    }

    @Test
    void emptySelectionIsA400() throws Exception {
        assertThat(client.send(get("?names="), BodyHandlers.ofString()).statusCode()).isEqualTo(400);
    }

    @Test
    void naiveVersionSends200AndAValidZipWithAnEmptyReport() throws Exception {
        doThrow(new IOException("disk error")).when(store).copyTo(eq("march-sales.csv"), any());

        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port
                + "/naive/zip?names=january-sales.csv,march-sales.csv")).build();
        HttpResponse<byte[]> response = client.send(request, BodyHandlers.ofByteArray());

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(unzip(response.body())).containsEntry("march-sales.csv", "");
    }

    @Test
    void failureOnASmallZipIsA500() throws Exception {
        doThrow(new IOException("disk error")).when(store).copyTo(eq("march-sales.csv"), any());

        HttpResponse<String> response = client.send(
                get("?names=january-sales.csv,march-sales.csv"), BodyHandlers.ofString());

        assertThat(response.statusCode()).isEqualTo(500);
    }

    @Test
    void failureAfterDataWasSentBreaksTheConnection() throws Exception {
        byte[] lots = new byte[1_000_000];
        new Random(1).nextBytes(lots); // does not compress, so it overflows the response buffer
        doAnswer(call -> {
            call.getArgument(1, OutputStream.class).write(lots);
            return null;
        }).when(store).copyTo(eq("january-sales.csv"), any());
        doThrow(new IOException("disk error")).when(store).copyTo(eq("march-sales.csv"), any());

        assertThatThrownBy(() -> client.send(
                get("?names=january-sales.csv,march-sales.csv"), BodyHandlers.ofByteArray()))
                .isInstanceOf(IOException.class);
    }

    @Test
    void twoEntriesWithTheSameNameAreRejected() throws Exception {
        try (ZipOutputStream zip = new ZipOutputStream(new ByteArrayOutputStream())) {
            zip.putNextEntry(new ZipEntry("sales.csv"));
            assertThatThrownBy(() -> zip.putNextEntry(new ZipEntry("sales.csv")))
                    .isInstanceOf(ZipException.class)
                    .hasMessage("duplicate entry: sales.csv");
        }
    }

    private static Map<String, String> unzip(byte[] bytes) throws IOException {
        Map<String, String> files = new LinkedHashMap<>();
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(bytes))) {
            for (ZipEntry entry; (entry = zip.getNextEntry()) != null; ) {
                files.put(entry.getName(), new String(zip.readAllBytes(), StandardCharsets.UTF_8));
            }
        }
        return files;
    }
}
