package com.example.naive;

import com.example.books.BookApplication;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = {BookApplication.class, NaiveExceptionHandler.class})
@AutoConfigureMockMvc
class NaiveExceptionHandlerTest {

    @Autowired
    MockMvc mvc;

    @ParameterizedTest(name = "{0}: should be {2}, is 500")
    @MethodSource("com.example.naive.ClientMistakes#all")
    void turnsEveryClientMistakeIntoA500(String mistake, MockHttpServletRequestBuilder request, int correctStatus)
            throws Exception {
        mvc.perform(request).andExpect(status().isInternalServerError());
    }
}
