package com.example.books;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.ExceptionHandlerMethodResolver;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.doThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class GlobalExceptionHandlerTest {

    @Autowired
    MockMvc mvc;

    @MockitoSpyBean
    BookService books;

    @ParameterizedTest(name = "{0}: {2}")
    @MethodSource("com.example.naive.ClientMistakes#all")
    void keepsTheRightStatusAndOneFormat(String mistake, MockHttpServletRequestBuilder request, int correctStatus)
            throws Exception {
        mvc.perform(request)                .andExpect(status().is(correctStatus))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(correctStatus));
    }

    @Test
    void missingBookIs404() throws Exception {
        mvc.perform(get("/api/books/99"))                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Book not found"))
                .andExpect(jsonPath("$.detail").value("Book with ID 99 not found"))
                .andExpect(jsonPath("$.bookId").value(99))
                // Spring Framework 7.1 no longer fills this in for you
                .andExpect(jsonPath("$.instance").doesNotExist());
    }

    @Test
    void duplicateIsbnIs409() throws Exception {
        String body = """
                {"isbn": "9780132350884", "title": "Clean Code", "author": "Robert C. Martin"}""";
        mvc.perform(post("/api/books").with(user("ann")).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/books").with(user("ann")).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate ISBN"));
    }

    @Test
    void validationListsEveryInvalidField() throws Exception {
        mvc.perform(post("/api/books").with(user("ann")).contentType(MediaType.APPLICATION_JSON).content("""
                        {"isbn": "123", "title": "", "author": "Joshua Bloch"}"""))                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.length()").value(2))
                .andExpect(jsonPath("$.errors[?(@.field == 'title')].message").value("Title is required"))
                .andExpect(jsonPath("$.errors[?(@.field == 'isbn')].message").value("ISBN must be 13 digits"));
    }

    @Test
    void anonymousDeleteIs401() throws Exception {
        mvc.perform(delete("/api/books/1"))                .andExpect(status().isUnauthorized())
                .andExpect(header().exists("WWW-Authenticate"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void wrongPasswordIs401InTheSameFormat() throws Exception {
        mvc.perform(get("/api/books/1").with(httpBasic("admin", "wrong")))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void bugIsLoggedButNeverLeaked(CapturedOutput output) throws Exception {
        doThrow(new IllegalStateException("password for db-prod-1 rejected")).when(books).get(7L);

        String body = mvc.perform(get("/api/books/7"))                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.errorId").exists())
                .andExpect(content().string(not(containsString("db-prod-1"))))
                .andReturn().getResponse().getContentAsString();

        String errorId = body.replaceAll(".*\"errorId\":\"([^\"]+)\".*", "$1");
        assertThat(output).contains("errorId=" + errorId).contains("password for db-prod-1 rejected");
    }

    @Test
    void secondHandlerForTheSameExceptionIsRejected() {
        class AmbiguousHandler extends ResponseEntityExceptionHandler {
            @ExceptionHandler(MethodArgumentNotValidException.class)
            ProblemDetail handle(MethodArgumentNotValidException ex) {
                return ex.getBody();
            }
        }
        assertThatThrownBy(() -> new ExceptionHandlerMethodResolver(AmbiguousHandler.class))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Ambiguous @ExceptionHandler method mapped");
    }
}
