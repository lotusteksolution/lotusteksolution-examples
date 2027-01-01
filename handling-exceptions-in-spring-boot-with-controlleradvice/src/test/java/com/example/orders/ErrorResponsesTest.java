package com.example.orders;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest
@Import(OrderService.class)
class ErrorResponsesTest {

    @Autowired
    MockMvc mvc;

    @Test
    void apiClientGetsJson404() throws Exception {
        mvc.perform(get("/api/orders/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Order 999 does not exist"));
    }

    @Test
    void visitorGetsHtml404() throws Exception {
        mvc.perform(get("/orders/999").accept(MediaType.TEXT_HTML))
                .andExpect(status().isNotFound())
                .andExpect(view().name("order-not-found"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("See all orders")));
    }

    @Test
    void apiClientGets409WhenTheOrderHasShipped() throws Exception {
        mvc.perform(post("/api/orders/2/cancel"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Order 2 has already shipped and can't be cancelled"));
    }

    @Test
    void visitorGoesBackToTheOrderWithAMessage() throws Exception {
        mvc.perform(post("/orders/2/cancel"))
                .andExpect(redirectedUrl("/orders/2"))
                .andExpect(flash().attribute("error", "Order 2 has already shipped and can't be cancelled"));
    }

    @Test
    void pagesRender() throws Exception {
        mvc.perform(get("/orders")).andExpect(status().isOk())
                .andExpect(content().string(containsString("USB-C dock")));
        mvc.perform(get("/orders/2").flashAttr("error", "Too late")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Too late")));
    }
}
