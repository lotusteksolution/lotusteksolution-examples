package com.example.greeting;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest(properties = "app.greeting.message=Welcome")
@AutoConfigureMockMvc
class GreetingApplicationTest {

    @TestConfiguration
    static class FixedClock {

        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2026-01-01T09:30:00Z"), ZoneOffset.UTC);
        }
    }

    @Autowired
    MockMvcTester mvc;

    @Test
    void allFiveAnnotationsWorkTogether() {
        assertThat(mvc.get().uri("/greet?name=Spring"))
                .hasStatusOk()
                .hasBodyTextEqualTo("Welcome, Spring! It is 09:30.");
    }
}
