package com.example.broken;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(classes = BrokenApp.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BrokenAppTest {

    @LocalServerPort
    int port;

    @Autowired
    Map<String, BrokenApp.Notification> notifications;

    @Test
    void mapKeysAreBeanNames() {
        assertThat(notifications).containsOnlyKeys("emailNotification");
    }

    @Test
    void shortNameIsA500() throws Exception {
        assertThat(post("/notify/email", "text/plain", "Hello").statusCode()).isEqualTo(500);
    }

    @Test
    void lowercasingAlsoBreaksTheFullBeanName() throws Exception {
        assertThat(post("/notify/emailNotification", "text/plain", "Hello").statusCode()).isEqualTo(500);
    }

    @Test
    void plainCurlDataArrivesUrlEncoded() throws Exception {
        // curl -d sends this content type unless you set another one
        HttpResponse<String> response = post("/echo", "application/x-www-form-urlencoded", "Hello via Email");

        assertThat(response.body()).isEqualTo("Hello+via+Email=");
    }

    @Test
    void enumPathVariableIsCaseSensitive() throws Exception {
        assertThat(post("/typed/EMAIL", "text/plain", "").statusCode()).isEqualTo(200);
        assertThat(post("/typed/email", "text/plain", "").statusCode()).isEqualTo(400);
    }

    private HttpResponse<String> post(String path, String contentType, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", contentType)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }
}
