package com.example.jwtsecurity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

/** Probes the real application with the demo users over HTTP, the way curl does in the article. */
class ProbeTest {

    static final String SECRET = "--jwt.secret=dGhpcy1pcy1hLXRlc3Qta2V5LW5ldmVyLXVzZS1pdC1pbi1wcm9k";

    @Test
    void demoUserCanLogInOverRealHttp() throws Exception {
        try (ConfigurableApplicationContext app = new SpringApplicationBuilder(JwtSecurityApplication.class)
                .properties("server.port=0")
                .run(SECRET, "--spring.profiles.active=demo")) {
            String base = "http://localhost:" + app.getEnvironment().getProperty("local.server.port");

            HttpResponse<String> login = send(HttpRequest.newBuilder(URI.create(base + "/auth"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString("{\"username\":\"user\",\"password\":\"password\"}")));
            String token = JsonPath.read(login.body(), "$.token");

            HttpResponse<String> hello = get(base + "/hello", token);
            assertEquals(200, hello.statusCode());
            assertEquals("Hello, user!", hello.body());
            assertEquals(403, get(base + "/admin/stats", token).statusCode());
            assertEquals(401, get(base + "/hello", "broken").statusCode());
        }
    }

    private static HttpResponse<String> get(String url, String token) throws Exception {
        return send(HttpRequest.newBuilder(URI.create(url)).header("Authorization", "Bearer " + token));
    }

    private static HttpResponse<String> send(HttpRequest.Builder request) throws Exception {
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
