package com.lotustek.gateway;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Client;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sun.net.httpserver.HttpServer;
import jakarta.servlet.http.Cookie;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class GatewaySecurityTest {

    static HttpServer stubServer;
    static final AtomicReference<String> lastPath = new AtomicReference<>();
    static final AtomicReference<String> lastAuthHeader = new AtomicReference<>();
    static final AtomicReference<String> lastCookieHeader = new AtomicReference<>();

    @BeforeAll
    static void startStubServer() throws IOException {
        stubServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        int port = stubServer.getAddress().getPort();
        String base = "http://127.0.0.1:" + port;

        stubServer.createContext("/realms/shop/.well-known/openid-configuration", exchange -> {
            String body = """
                {
                  "issuer": "%s/realms/shop",
                  "authorization_endpoint": "%s/realms/shop/auth",
                  "token_endpoint": "%s/realms/shop/token",
                  "jwks_uri": "%s/realms/shop/certs",
                  "end_session_endpoint": "%s/realms/shop/logout",
                  "response_types_supported": ["code"],
                  "subject_types_supported": ["public"],
                  "id_token_signing_alg_values_supported": ["RS256"]
                }
                """.formatted(base, base, base, base, base);
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });

        stubServer.createContext("/orders", exchange -> {
            lastPath.set(exchange.getRequestURI().getPath());
            lastAuthHeader.set(exchange.getRequestHeaders().getFirst("Authorization"));
            lastCookieHeader.set(exchange.getRequestHeaders().getFirst("Cookie"));
            byte[] bytes = """
                {"id":7,"product":"Mechanical Keyboard","total":129.00}
                """.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });

        stubServer.start();
    }

    @AfterAll
    static void stopStubServer() {
        if (stubServer != null) {
            stubServer.stop(0);
        }
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        String base = "http://127.0.0.1:" + stubServer.getAddress().getPort();
        registry.add("spring.security.oauth2.client.provider.keycloak.issuer-uri",
            () -> base + "/realms/shop");
        registry.add("ORDERS_URI", () -> base);
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    OAuth2AuthorizedClientRepository authorizedClients;

    @Autowired
    ClientRegistrationRepository clientRegistrations;

    @Test
    void storesTokensInSharedHttpSessionNotInstanceMemory() {
        assertThat(authorizedClients)
            .isInstanceOf(HttpSessionOAuth2AuthorizedClientRepository.class);
    }

    @Test
    void apiAndBffEndpointsReturn401InsteadOf302Redirect() throws Exception {
        mvc.perform(get("/api/orders/7"))
            .andExpect(status().isUnauthorized());

        mvc.perform(get("/bff/me"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void bffMeReturnsUserAndRolesWithoutAnyToken() throws Exception {
        mvc.perform(get("/bff/me")
                .with(oidcLogin().idToken(id -> id
                    .subject("ana-sub")
                    .claim("preferred_username", "ana")
                    .claim("roles", List.of("USER")))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("ana"))
            .andExpect(jsonPath("$.roles[0]").value("USER"))
            .andExpect(jsonPath("$.token").doesNotExist())
            .andExpect(jsonPath("$.accessToken").doesNotExist());
    }

    @Test
    void logoutRequiresCsrfTokenAndReturns202WithLocationHeader() throws Exception {
        var login = oidcLogin()
            .clientRegistration(clientRegistrations.findByRegistrationId("keycloak"))
            .idToken(id -> id.subject("ana-sub").claim("preferred_username", "ana"));

        // Missing CSRF header is rejected
        mvc.perform(post("/logout").with(login))
            .andExpect(status().isForbidden());

        // First request issues the readable XSRF-TOKEN cookie via csrf.spa()
        var session = new MockHttpSession();
        var meResult = mvc.perform(get("/bff/me").session(session).with(login))
            .andExpect(status().isOk())
            .andReturn();

        Cookie xsrfCookie = meResult.getResponse().getCookie("XSRF-TOKEN");
        assertThat(xsrfCookie).isNotNull();
        assertThat(xsrfCookie.isHttpOnly()).isFalse();

        // Echoing XSRF-TOKEN in X-XSRF-TOKEN succeeds with 202 + OIDC logout URL
        mvc.perform(post("/logout")
                .session(session)
                .with(login)
                .cookie(xsrfCookie)
                .header("X-XSRF-TOKEN", xsrfCookie.getValue()))
            .andExpect(status().isAccepted())
            .andExpect(header().string("Location",
                org.hamcrest.Matchers.containsString("/realms/shop/logout")));
    }

    @Test
    void tokenRelaySwapsSessionCookieForBearerJwtAndStripsCookie() throws Exception {
        lastPath.set(null);
        lastAuthHeader.set(null);
        lastCookieHeader.set(null);

        var registration = clientRegistrations.findByRegistrationId("keycloak");
        var accessToken = new OAuth2AccessToken(
            OAuth2AccessToken.TokenType.BEARER,
            "server-side-jwt-value",
            Instant.now().minusSeconds(10),
            Instant.now().plusSeconds(300));

        mvc.perform(get("/api/orders/7")
                .cookie(new Cookie("SESSION", "browser-only-session-id"))
                .with(oidcLogin()
                    .clientRegistration(registration)
                    .idToken(id -> id.subject("ana-sub").claim("preferred_username", "ana")))
                .with(oauth2Client("keycloak")
                    .clientRegistration(registration)
                    .accessToken(accessToken)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.product").value("Mechanical Keyboard"));

        assertThat(lastPath.get()).isEqualTo("/orders/7");
        assertThat(lastAuthHeader.get()).isEqualTo("Bearer server-side-jwt-value");
        assertThat(lastCookieHeader.get()).isNull();
    }
}
