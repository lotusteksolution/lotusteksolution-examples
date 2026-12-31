package com.example.userservice;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@SpringBootTest
@AutoConfigureMockMvc
class UserApiTest {

    @Autowired MockMvcTester mvc;

    @Test
    void registersOnceThenAnswers409() {
        assertThat(post("{\"name\":\"Cleo\",\"email\":\"Cleo@Example.com\"}")).hasStatus(201)
                .bodyJson().extractingPath("$.email").isEqualTo("cleo@example.com");
        assertThat(post("{\"name\":\"Cleo\",\"email\":\"cleo@example.com\"}")).hasStatus(409);
        assertThat(mvc.get().uri("/users")).hasStatusOk().bodyText().contains("cleo@example.com");
    }

    @Test
    void rejectsBadInputAndUnknownUsers() {
        assertThat(post("{\"name\":\"\",\"email\":\"nope\"}")).hasStatus(400);
        assertThat(mvc.get().uri("/users/999999/welcome")).hasStatus(404);
    }

    private MvcTestResult post(String json) {
        return mvc.post().uri("/users").contentType(MediaType.APPLICATION_JSON).content(json).exchange();
    }
}
