package com.example.scopes;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WebScopeTest {

    @Autowired
    MockMvc mvc;

    @Test
    void everySessionHasItsOwnCart() throws Exception {
        MockHttpSession ann = new MockHttpSession();
        MockHttpSession bob = new MockHttpSession();

        mvc.perform(post("/cart/keyboard").session(ann)).andExpect(status().isOk());
        mvc.perform(post("/cart/mouse").session(bob)).andExpect(status().isOk());

        mvc.perform(get("/cart").session(ann)).andExpect(content().json("[\"keyboard\"]"));
        mvc.perform(post("/checkout").session(bob)).andExpect(jsonPath("$.total").value(25));
        mvc.perform(post("/checkout").session(ann)).andExpect(jsonPath("$.total").value(80));
    }

    @Test
    void everyRequestHasItsOwnIdEvenInTheSameSession() throws Exception {
        MockHttpSession ann = new MockHttpSession();

        assertThat(checkoutRequestId(ann)).isNotEqualTo(checkoutRequestId(ann));
    }

    @Test
    void unknownItemIsNotFound() throws Exception {
        mvc.perform(post("/cart/unicorn")).andExpect(status().isNotFound());
    }

    private String checkoutRequestId(MockHttpSession session) throws Exception {
        String json = mvc.perform(post("/checkout").session(session))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$.requestId");
    }
}
