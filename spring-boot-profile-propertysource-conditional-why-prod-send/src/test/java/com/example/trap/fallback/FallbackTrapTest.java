package com.example.trap.fallback;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.configdemo.email.EmailSender;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;

class FallbackTrapTest {

    @Test
    void prodProfileGetsTheRealSender() {
        try (var context = SpringApplication.run(FallbackTrapApplication.class,
                "--spring.profiles.active=prod")) {
            assertThat(context.getBean(EmailSender.class)).isInstanceOf(RealEmailSender.class);
        }
    }

    @Test
    void misspelledProfileStartsFineWithTheMock() {
        try (var context = SpringApplication.run(FallbackTrapApplication.class,
                "--spring.profiles.active=production")) {
            assertThat(context.getBean(EmailSender.class)).isInstanceOf(MockEmailSender.class);
        }
    }
}
