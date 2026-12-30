package com.lotustek.portal;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** Runs a real Tomcat, because MockMvc knows nothing about proxies or cookie attributes. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class BehindProxyTest {

    @TempDir
    static Path folder;

    @LocalServerPort
    int port;

    @DynamicPropertySource
    static void metadata(DynamicPropertyRegistry registry) {
        registry.add("ENTRA_METADATA_URI", () -> EntraLoginTest.writeMetadata(folder));
    }

    @Test
    void usesThePublicHttpsUrlAndACrossSiteCookie() throws Exception {
        HttpRequest request = HttpRequest
            .newBuilder(URI.create("http://localhost:" + port + "/saml2/authenticate/entra"))
            .header("X-Forwarded-Proto", "https")
            .header("X-Forwarded-Host", "portal.example.com")
            .header("X-Forwarded-Port", "443")
            .build();
        HttpResponse<Void> response = HttpClient.newHttpClient()
            .send(request, HttpResponse.BodyHandlers.discarding());

        String xml = FakeEntra.authnRequest(response.headers().firstValue("Location").orElseThrow());
        assertThat(FakeEntra.attribute(xml, "AssertionConsumerServiceURL"))
            .isEqualTo("https://portal.example.com/login/saml2/sso/entra");
        assertThat(response.headers().allValues("Set-Cookie"))
            .anySatisfy(cookie -> assertThat(cookie).startsWith("JSESSIONID=").contains("Secure", "SameSite=None"));
    }
}
