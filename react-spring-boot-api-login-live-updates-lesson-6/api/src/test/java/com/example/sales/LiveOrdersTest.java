package com.example.sales;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(EmbeddedDatabase.class)
@WithMockUser
@Transactional
class LiveOrdersTest {

  @Autowired
  MockMvc mvc;

  @Test
  void aNewSaleReachesTheOpenStream() throws Exception {
    var stream = mvc.perform(get("/api/orders/stream"))
        .andExpect(status().isOk())
        .andExpect(request().asyncStarted())
        .andReturn();

    addSale("Nora Quinn", "Monitor")
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.amountCents").value(27900));

    assertThat(stream.getResponse().getContentAsString())
        .contains("event:order")
        .contains("\"customer\":\"Nora Quinn\"");
  }

  @Test
  void refusesAnUnknownProductAndAnEmptyCustomer() throws Exception {
    addSale("Nora Quinn", "Yacht").andExpect(status().isBadRequest());
    addSale("", "Monitor").andExpect(status().isBadRequest());
  }

  private ResultActions addSale(String customer, String product) throws Exception {
    return mvc.perform(post("/api/orders")
        .cookie(new Cookie("XSRF-TOKEN", "test-token"))
        .header("X-XSRF-TOKEN", "test-token")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {"customer": "%s", "product": "%s"}
            """.formatted(customer, product)));
  }
}
