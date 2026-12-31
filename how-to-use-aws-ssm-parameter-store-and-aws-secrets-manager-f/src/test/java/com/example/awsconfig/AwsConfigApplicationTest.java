package com.example.awsconfig;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** Boots the whole app. aws.endpointUrl is a standard SDK setting, so no test-only beans are needed. */
@SpringBootTest(properties = "app.db.url=jdbc:h2:mem:app;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class AwsConfigApplicationTest {

    static final FakeAws AWS = new FakeAws();

    static {
        AWS.parameters.put("/myapp/feature/newCheckout", "true");
        AWS.putDbSecret("myapp/database/credentials", "app", "secret");
        System.setProperty("aws.endpointUrl", AWS.url());
    }

    @Autowired
    MockMvc mvc;

    @AfterAll
    static void stop() {
        System.clearProperty("aws.endpointUrl");
        AWS.close();
    }

    @Test
    void readsTheFlagFromParameterStore() throws Exception {
        mvc.perform(get("/api/config/feature/new-checkout"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"newCheckoutEnabled\":true}"));
    }

    @Test
    void logsInWithTheSecret() throws Exception {
        mvc.perform(get("/api/config/db-check"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"databaseLoginWorks\":true}"));
    }
}
