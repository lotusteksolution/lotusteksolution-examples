package com.example.orders;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** The curl walkthrough from the article, as a test. */
class OrderControllerTest extends SqsTestBase {

    @Autowired
    OrderController controller;

    @Test
    void outageThenRedrive() throws Exception {
        MockMvc http = MockMvcBuilders.standaloneSetup(controller).build();

        http.perform(put("/demo/payment-outage").param("active", "true")).andExpect(status().isOk());
        int sequence = 1;
        for (String type : new String[] {"CREATED", "PAID", "SHIPPED"}) {
            http.perform(post("/events").contentType(MediaType.APPLICATION_JSON).content("""
                    {"orderId":"42","sequence":%d,"type":"%s"}""".formatted(sequence++, type)))
                    .andExpect(status().isAccepted());
        }
        awaitDeadLetters(2);
        http.perform(get("/orders/42/steps")).andExpect(content().json("[\"CREATED\"]"));
        http.perform(get("/dead-letters/count")).andExpect(content().string("2"));

        http.perform(put("/demo/payment-outage").param("active", "false")).andExpect(status().isOk());
        http.perform(post("/dead-letters/redrive")).andExpect(content().json("{\"moved\":2}"));

        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> http.perform(get("/orders/42/steps"))
                .andExpect(content().json("[\"CREATED\",\"PAID\",\"SHIPPED\"]")));
    }
}
