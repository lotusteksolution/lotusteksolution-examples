package com.example.sales;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(EmbeddedDatabase.class)
@WithMockUser
class OrderApiTest {

  @Autowired
  MockMvc mvc;

  @Test
  void returnsTheOrdersOfTheLastYear() throws Exception {
    mvc.perform(get("/api/orders"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(240))
        .andExpect(jsonPath("$[0].id").value("ORD-1240"))
        .andExpect(jsonPath("$[0].date").isString())
        .andExpect(jsonPath("$[0].amountCents").isNumber());
  }

  @Test
  void returnsFewerOrdersForAShorterPeriod() throws Exception {
    mvc.perform(get("/api/orders").param("days", "1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1));
  }
}
