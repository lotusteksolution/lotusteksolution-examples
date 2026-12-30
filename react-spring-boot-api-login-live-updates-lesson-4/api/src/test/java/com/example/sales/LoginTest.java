package com.example.sales;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@Import(EmbeddedDatabase.class)
class LoginTest {

  @Autowired
  MockMvc mvc;

  @Test
  void ordersNeedALogin() throws Exception {
    mvc.perform(get("/api/orders")).andExpect(status().isUnauthorized());
  }

  @Test
  void theSessionOpensTheApiUntilLogout() throws Exception {
    var login = login("demo-password").andExpect(status().isNoContent()).andReturn();
    var session = (MockHttpSession) login.getRequest().getSession();

    mvc.perform(get("/api/me").session(session))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("demo"));

    var token = csrfCookie();
    mvc.perform(post("/api/logout").session(session).cookie(token).header("X-XSRF-TOKEN", token.getValue()))
        .andExpect(status().isNoContent());
    assertThat(session.isInvalid()).isTrue();
  }

  @Test
  void aWrongPasswordIsRefused() throws Exception {
    login("wrong").andExpect(status().isUnauthorized());
  }

  @Test
  void aLoginWithoutTheCsrfTokenIsRefused() throws Exception {
    mvc.perform(post("/api/login").param("username", "demo").param("password", "demo-password"))
        .andExpect(status().is4xxClientError());
    mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
  }

  private ResultActions login(String password) throws Exception {
    var token = csrfCookie();
    return mvc.perform(post("/api/login")
        .cookie(token)
        .header("X-XSRF-TOKEN", token.getValue())
        .param("username", "demo")
        .param("password", password));
  }

  // Every answer sets the cookie, even a 401. The browser does the same before the login form is sent.
  private Cookie csrfCookie() throws Exception {
    return mvc.perform(get("/api/me")).andReturn().getResponse().getCookie("XSRF-TOKEN");
  }
}
