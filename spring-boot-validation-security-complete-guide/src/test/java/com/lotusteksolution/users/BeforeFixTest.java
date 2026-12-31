package com.lotusteksolution.users;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.validation.Valid;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Proves the leaks: these tests pass because the setup is wrong. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("before")
@Import(BeforeFixTest.AnnotatedController.class)
class BeforeFixTest {

    @RestController
    static class AnnotatedController {

        @PreAuthorize("hasRole('ADMIN')")
        @PostMapping("/api/annotated-users")
        String createUser(@Valid @RequestBody UserRequest request) {
            return "created";
        }
    }

    @Autowired
    MockMvc mvc;

    @Test
    void preAuthorizeOnTheControllerIsStillTooLate() throws Exception {
        mvc.perform(post("/api/annotated-users").with(user("ana@example.com").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/annotated-users").with(user("ana@example.com").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Cleo", "email": "cleo@example.com", "creditLimit": 100}"""))
                .andExpect(status().isForbidden());
    }

    @Test
    void userWithoutTheRoleIsToldTheValidationRules() throws Exception {
        mvc.perform(post("/api/users").with(user("ana@example.com").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "email": "nope", "creditLimit": 999999}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0]").value("creditLimit: Credit limit must be at most 5000"));
    }

    @Test
    void securedIsIgnoredSoAnyUserCanDelete() throws Exception {
        mvc.perform(delete("/api/users/ben@example.com").with(user("ana@example.com").roles("USER")))
                .andExpect(status().isNoContent());
    }
}
