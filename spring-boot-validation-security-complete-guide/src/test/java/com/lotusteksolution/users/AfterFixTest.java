package com.lotusteksolution.users;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AfterFixTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserService userService;

    @ParameterizedTest(name = "{0} sending creditLimit {1} gets {2}")
    @CsvSource({
            "USER,    999999, 403",   // wrong role: refused before the body is read
            "USER,    500,    403",
            "SUPPORT, 999999, 400",   // right role, bad data
            "SUPPORT, 3000,   403",   // valid data, but over this role's own limit
            "SUPPORT, 1000,   201",
            "ADMIN,   3000,   201"
    })
    void roleFirstThenDataThenBusinessRule(String role, int creditLimit, int expected) throws Exception {
        String email = role.toLowerCase() + creditLimit + "@example.com";
        mvc.perform(post("/api/users").with(user("caller@example.com").roles(role))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "New user", "email": "%s", "creditLimit": %d}""".formatted(email, creditLimit)))
                .andExpect(status().is(expected));
    }

    @Test
    void anonymousCallerGets401EvenWithABadBody() throws Exception {
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminSeesEveryBrokenField() throws Exception {
        mvc.perform(post("/api/users").with(user("admin@example.com").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "email": "nope", "creditLimit": 999999}"""))
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {
                          "detail": "Invalid request content.",
                          "status": 400,
                          "title": "Bad Request",
                          "errors": [
                            "creditLimit: Credit limit must be at most 5000",
                            "email: Email format is invalid",
                            "name: Name is required"
                          ]
                        }""", JsonCompareMode.STRICT));
    }

    @Test
    void userReadsOwnProfileOnly() throws Exception {
        mvc.perform(get("/api/users/ana@example.com").with(user("ana@example.com").roles("USER")))
                .andExpect(status().isOk());
        mvc.perform(get("/api/users/ben@example.com").with(user("ana@example.com").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void badPathVariableIsA400() throws Exception {
        mvc.perform(get("/api/users/nope").with(user("ana@example.com").roles("USER")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void onlyAdminDeletes() throws Exception {
        mvc.perform(delete("/api/users/ben@example.com").with(user("ana@example.com").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void securedWorksWithoutTheUrlRule() {
        assertThatThrownBy(() -> userService.deleteUser("ben@example.com"))
                .isInstanceOf(AccessDeniedException.class);
    }
}
