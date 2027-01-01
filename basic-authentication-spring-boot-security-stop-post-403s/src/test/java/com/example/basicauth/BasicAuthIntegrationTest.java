package com.example.basicauth;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BasicAuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserDetailsService userDetailsService;

    @Test
    void publicEndpointAllowsAnonymousAccess() throws Exception {
        mockMvc.perform(get("/api/public/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void protectedEndpointWithoutCredentialsReturns401WithWwwAuthenticate() throws Exception {
        mockMvc.perform(get("/api/notes"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, containsString("Basic realm=\"Notes API\"")))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    void protectedEndpointWithWrongPasswordReturns401() throws Exception {
        mockMvc.perform(get("/api/notes").with(httpBasic("alice", "wrong-password")))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, containsString("Basic")));
    }

    @Test
    void validBasicAuthReturnsNotesWithoutCreatingHttpSession() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/notes").with(httpBasic("alice", "alice-secret")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user").value("alice"))
                .andReturn();

        assertThat(result.getRequest().getSession(false)).isNull();
    }

    @Test
    void postRequestSucceedsWithBasicAuthAndNoCsrfToken() throws Exception {
        mockMvc.perform(post("/api/notes")
                        .with(httpBasic("alice", "alice-secret"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Ship Spring Boot 4 upgrade\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Ship Spring Boot 4 upgrade"))
                .andExpect(jsonPath("$.author").value("alice"));
    }

    @Test
    void standardUserCallingAdminEndpointGets403Json() throws Exception {
        mockMvc.perform(get("/api/admin/audit").with(httpBasic("alice", "alice-secret")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    @Test
    void adminUserCanAccessAdminEndpoint() throws Exception {
        mockMvc.perform(get("/api/admin/audit").with(httpBasic("admin", "admin-secret")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.viewer").value("admin"));
    }

    @Test
    void storedPasswordUsesDelegatingBcryptHash() {
        UserDetails alice = userDetailsService.loadUserByUsername("alice");
        assertThat(alice.getPassword()).startsWith("{bcrypt}");
        assertThat(alice.getPassword()).doesNotContain("alice-secret");
    }
}
