package com.example.cloudconfig;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/** Starts the whole app with its real application.yaml. Only the AWS endpoint and the JDBC URL change. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:shop")
@AutoConfigureMockMvc
class CloudConfigApplicationTest {

    private static final FakeAws AWS = new FakeAws()
            .parameter("/myapp/feature/newCheckout", "true")
            .parameter("/myapp/checkout/maxItems", "50")
            .secret("myapp/database/credentials", """
                    {"username": "dbuser", "password": "s3cret"}""");

    static {
        // Must be set before Spring starts, because the imports are loaded first
        System.setProperty("spring.cloud.aws.endpoint", AWS.url());
    }

    @AfterAll
    static void stopAws() {
        System.clearProperty("spring.cloud.aws.endpoint");
        AWS.close();
    }

    @Test
    void parametersReachTheController(@Autowired MockMvcTester mvc) {
        assertThat(mvc.get().uri("/checkout/settings")).hasStatusOk()
                .bodyJson().isStrictlyEqualTo("""
                        {"newCheckout": true, "maxItems": 50}""");
    }

    @Test
    void theDataSourceLogsInWithTheSecret(@Autowired JdbcTemplate jdbc) {
        assertThat(jdbc.queryForObject("SELECT CURRENT_USER", String.class)).isEqualTo("DBUSER");
    }
}
