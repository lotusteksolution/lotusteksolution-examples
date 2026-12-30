package com.example.saml;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

import com.example.saml.DevIdp.LoginRequest;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.UriUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class SamlLoginTest {

    static final DevIdp idp = DevIdp.start(0);

    @DynamicPropertySource
    static void useDevIdp(DynamicPropertyRegistry registry) {
        registry.add("SAML_IDP_METADATA_URI", idp::metadataUri);
    }

    @AfterAll
    static void stopIdp() {
        idp.close();
    }

    @Autowired
    MockMvc mvc;

    @LocalServerPort
    int port;

    /** Step 1 of every login: the app stores a request in the session and redirects to the IdP. */
    record Started(MockHttpSession session, LoginRequest request, String relayState) {
    }

    Started startLogin() throws Exception {
        return startLogin(new MockHttpSession());
    }

    Started startLogin(MockHttpSession session) throws Exception {
        MvcResult result = mvc.perform(get("/saml2/authenticate/company").session(session))
            .andExpect(status().isFound())
            .andReturn();
        String location = result.getResponse().getRedirectedUrl();
        assertThat(location).startsWith(idp.url() + "/sso?");
        var query = UriComponentsBuilder.fromUriString(location).build().getQueryParams();
        String samlRequest = UriUtils.decode(query.getFirst("SAMLRequest"), StandardCharsets.UTF_8);
        String relayState = UriUtils.decode(query.getFirst("RelayState"), StandardCharsets.UTF_8);
        return new Started((MockHttpSession) result.getRequest().getSession(), DevIdp.read(samlRequest), relayState);
    }

    ResultActions postToApp(MockHttpSession session, String samlResponse, String relayState) throws Exception {
        return mvc.perform(post("/login/saml2/sso/company").session(session)
            .param("SAMLResponse", samlResponse)
            .param("RelayState", relayState));
    }

    MockHttpSession loginAs(DevIdp.User user) throws Exception {
        Started login = startLogin();
        MvcResult result = postToApp(login.session(), idp.respond(login.request(), user), login.relayState())
            .andExpect(redirectedUrl("/"))
            .andReturn();
        return (MockHttpSession) result.getRequest().getSession();
    }

    @Test
    void apiAnswers401InsteadOfRedirectingFetchToTheIdp() throws Exception {
        mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void signedAssertionLogsInAndMapsOnlyKnownGroups() throws Exception {
        MockHttpSession session = loginAs(DevIdp.ANA);

        mvc.perform(get("/api/me").session(session))
            .andExpect(status().isOk())
            .andExpect(content().json("""
                    {"username": "ana@example.com", "displayName": "Ana Ruiz",
                     "roles": ["ROLE_PAYROLL", "ROLE_USER"]}
                    """));
        mvc.perform(get("/api/payroll").session(session)).andExpect(status().isOk());
    }

    @Test
    void userWithoutThePayrollGroupGets403() throws Exception {
        MockHttpSession session = loginAs(DevIdp.BEN);

        mvc.perform(get("/api/payroll").session(session)).andExpect(status().isForbidden());
    }

    @Test
    void changedAssertionIsRejected() throws Exception {
        Started login = startLogin();
        String xml = new String(Base64.getDecoder().decode(idp.respond(login.request(), DevIdp.BEN)),
                StandardCharsets.UTF_8);
        String forged = xml.replace("engineering", "hr-payroll");
        assertThat(forged).isNotEqualTo(xml);

        postToApp(login.session(), Base64.getEncoder().encodeToString(forged.getBytes(StandardCharsets.UTF_8)),
                login.relayState())
            .andExpect(redirectedUrl("/?error=saml"));
    }

    @Test
    void expiredAssertionIsRejected() throws Exception {
        Started login = startLogin();
        Instant anHourAgo = Instant.now().minus(Duration.ofHours(1));

        postToApp(login.session(), idp.respond(login.request(), DevIdp.ANA, anHourAgo), login.relayState())
            .andExpect(redirectedUrl("/?error=saml"));
    }

    @Test
    void validAssertionFailsWhenTheSessionCookieIsLost() throws Exception {
        Started login = startLogin();

        postToApp(new MockHttpSession(), idp.respond(login.request(), DevIdp.ANA), login.relayState())
            .andExpect(redirectedUrl("/?error=saml"));
    }

    @Test
    void sessionCookieSurvivesTheCrossSitePost() throws Exception {
        HttpRequest request = HttpRequest
            .newBuilder(URI.create("http://localhost:" + port + "/saml2/authenticate/company")).build();
        var response = HttpClient.newHttpClient().send(request, BodyHandlers.discarding());

        assertThat(response.headers().allValues("Set-Cookie"))
            .anySatisfy(header -> assertThat(header)
                .contains("JSESSIONID=", "SameSite=None", "Secure", "HttpOnly"));
    }

    @Test
    void logoutNeedsTheCsrfTokenAndEndsTheSession() throws Exception {
        MockHttpSession session = loginAs(DevIdp.ANA);
        Cookie csrf = mvc.perform(get("/api/me").session(session))
            .andReturn().getResponse().getCookie("XSRF-TOKEN");

        mvc.perform(post("/logout").session(session).cookie(csrf)).andExpect(status().isForbidden());
        mvc.perform(post("/logout").session(session).cookie(csrf).header("X-XSRF-TOKEN", csrf.getValue()))
            .andExpect(status().isNoContent());
        assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void loginReturnsToTheAppNotToTheApiCallThatFailed() throws Exception {
        MockHttpSession session = (MockHttpSession) mvc.perform(get("/api/me"))
            .andReturn().getRequest().getSession();
        assertThat(session.getAttribute("SPRING_SECURITY_SAVED_REQUEST")).asString().contains("/api/me");
        Started login = startLogin(session);

        postToApp(login.session(), idp.respond(login.request(), DevIdp.ANA), login.relayState())
            .andExpect(redirectedUrl("/"));
    }

    @Test
    void httpsProxyHeadersEndUpInTheSamlUrls() throws Exception {
        mvc.perform(get("/saml2/metadata/company")
                .header("X-Forwarded-Proto", "https")
                .header("X-Forwarded-Host", "app.example.com"))
            .andExpect(content().string(containsString("https://app.example.com/login/saml2/sso/company")));
    }

    @Test
    void metadataShowsTheUrlsTheIdpAdminNeeds() throws Exception {
        mvc.perform(get("/saml2/metadata/company"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("/login/saml2/sso/company")))
            .andExpect(content().string(containsString("/saml2/service-provider-metadata/company")));
    }
}
