package com.lotusteksolution.users;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.ProblemDetail;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Proves what a catch-all exception handler does to a refused call. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(CommonMistakesTest.CatchAllHandler.class)
class CommonMistakesTest {

    @RestControllerAdvice
    static class CatchAllHandler {

        @ExceptionHandler(Exception.class)
        ProblemDetail handle(Exception ex) {
            return ProblemDetail.forStatus(500);
        }
    }

    @Autowired
    MockMvc mvc;

    @Test
    void accessDeniedBecomesA500() throws Exception {
        mvc.perform(get("/api/users/ben@example.com").with(user("ana@example.com").roles("USER")))
                .andExpect(status().isInternalServerError());
    }
}
