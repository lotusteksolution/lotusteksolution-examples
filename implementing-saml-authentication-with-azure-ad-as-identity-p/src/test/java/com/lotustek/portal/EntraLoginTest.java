package com.lotustek.portal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class EntraLoginTest {

    static final FakeEntra ENTRA = new FakeEntra();
    static final String ADMIN_GROUP = "3f1c2a9e-5b7d-4c1e-9a52-0d6f8e4b7a10";

    @TempDir
    static Path folder;

    @Autowired
    MockMvc mvc;

    @DynamicPropertySource
    static void metadata(DynamicPropertyRegistry registry) {
        registry.add("ENTRA_METADATA_URI", () -> writeMetadata(folder));
    }

    static String writeMetadata(Path folder) {
        try {
            return Files.writeString(folder.resolve("entra.xml"), ENTRA.metadata()).toUri().toString();
        }
        catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    @Test
    void apiCallsGet401InsteadOfARedirect() throws Exception {
        mvc.perform(get("/api/me"))
            .andExpect(status().isUnauthorized())
            .andExpect(header().doesNotExist("Location"));
    }

    @Test
    void loginLinkSendsTheBrowserToEntra() throws Exception {
        mvc.perform(get("/saml2/authenticate/entra"))
            .andExpect(status().isFound())
            .andExpect(header().string("Location", startsWith(FakeEntra.LOGIN_URL + "?SAMLRequest=")));
    }

    @Test
    void appRoleBecomesASpringRole() throws Exception {
        MockHttpSession session = login(Map.of(
            EntraClaims.EMAIL, List.of("mai@example.com"),
            EntraClaims.DISPLAY_NAME, List.of("Mai Tran"),
            EntraClaims.ROLE, List.of("ADMIN")));

        mvc.perform(get("/api/me").session(session))
            .andExpect(status().isOk())
            .andExpect(cookie().exists("XSRF-TOKEN"))
            .andExpect(jsonPath("$.username").value("mai@example.com"))
            .andExpect(jsonPath("$.name").value("Mai Tran"))
            .andExpect(jsonPath("$.email").value("mai@example.com"))
            .andExpect(jsonPath("$.roles", hasItem("ADMIN")));
        publish(session).andExpect(status().isCreated());
    }

    @Test
    void mappedGroupIdBecomesASpringRole() throws Exception {
        MockHttpSession session = login(Map.of(EntraClaims.GROUPS, List.of("another-group", ADMIN_GROUP)));

        publish(session).andExpect(status().isCreated());
    }

    @Test
    void unmappedGroupGets403() throws Exception {
        MockHttpSession session = login(Map.of(EntraClaims.GROUPS, List.of("another-group")));

        mvc.perform(get("/api/me").session(session))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.roles", not(hasItem("ADMIN"))));
        publish(session).andExpect(status().isForbidden());
    }

    @Test
    void tooManyGroupsIsLogged(CapturedOutput output) throws Exception {
        login(Map.of(EntraClaims.GROUPS_OVERAGE, List.of("https://graph.windows.net/link")));

        assertThat(output).contains("Entra left out the groups of mai@example.com");
    }

    @Test
    void loginFailsWhenTheSessionCookieIsLost() throws Exception {
        String requestId = startLogin(new MockHttpSession());

        mvc.perform(post("/login/saml2/sso/entra")
                .param("SAMLResponse", ENTRA.response(requestId, Map.of(EntraClaims.ROLE, List.of("ADMIN")))))
            .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void postWithoutCsrfTokenGets403() throws Exception {
        MockHttpSession session = login(Map.of(EntraClaims.ROLE, List.of("ADMIN")));

        mvc.perform(post("/api/announcements").session(session)
                .contentType(MediaType.APPLICATION_JSON).content("{\"text\":\"Hi\"}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void logoutReturns204ForFetch() throws Exception {
        MockHttpSession session = login(Map.of(EntraClaims.ROLE, List.of("ADMIN")));

        mvc.perform(withCsrf(post("/logout"), session)).andExpect(status().isNoContent());
        assertThat(session.isInvalid()).isTrue();
    }

    private ResultActions publish(MockHttpSession session) throws Exception {
        return mvc.perform(withCsrf(post("/api/announcements"), session)
            .contentType(MediaType.APPLICATION_JSON).content("{\"text\":\"Hi\"}"));
    }

    /** Does what the React app does: copies the XSRF-TOKEN cookie into the X-XSRF-TOKEN header. */
    private MockHttpServletRequestBuilder withCsrf(MockHttpServletRequestBuilder request, MockHttpSession session)
            throws Exception {
        Cookie token = mvc.perform(get("/api/me").session(session)).andReturn().getResponse().getCookie("XSRF-TOKEN");
        return request.session(session).cookie(token).header("X-XSRF-TOKEN", token.getValue());
    }

    /** The whole round trip: 401, login link, Entra, signed POST back, and a session. */
    private MockHttpSession login(Map<String, List<String>> claims) throws Exception {
        MockHttpSession session = new MockHttpSession();
        mvc.perform(get("/api/me").session(session)).andExpect(status().isUnauthorized());
        String requestId = startLogin(session);

        mvc.perform(post("/login/saml2/sso/entra").session(session)
                .param("SAMLResponse", ENTRA.response(requestId, claims)))
            .andExpect(redirectedUrl("/"));
        return session;
    }

    private String startLogin(MockHttpSession session) throws Exception {
        String location = mvc.perform(get("/saml2/authenticate/entra").session(session))
            .andReturn().getResponse().getHeader("Location");
        return FakeEntra.attribute(FakeEntra.authnRequest(location), "ID");
    }
}
