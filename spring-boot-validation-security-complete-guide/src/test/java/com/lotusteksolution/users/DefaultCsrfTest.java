package com.lotusteksolution.users;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** @EnableMethodSecurity and no SecurityFilterChain bean: Boot's default chain keeps CSRF protection on. */
@SpringBootTest(classes = DefaultCsrfTest.AppWithDefaultChain.class)
@AutoConfigureMockMvc
class DefaultCsrfTest {

    @EnableAutoConfiguration
    @EnableMethodSecurity
    @Import({DemoAccounts.class, UserController.class, UserService.class})
    static class AppWithDefaultChain {
    }

    @Autowired
    MockMvc mvc;

    @Test
    void adminWithValidDataStillGets403() throws Exception {
        mvc.perform(validPostAsAdmin()).andExpect(status().isForbidden());
    }

    @Test
    void theOnlyThingMissingWasTheCsrfToken() throws Exception {
        mvc.perform(validPostAsAdmin().with(csrf())).andExpect(status().isCreated());
    }

    private static MockHttpServletRequestBuilder validPostAsAdmin() {
        return post("/api/users").with(user("admin@example.com").roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "Cleo", "email": "cleo@example.com", "creditLimit": 100}""");
    }
}
