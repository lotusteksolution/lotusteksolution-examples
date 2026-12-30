package com.example.trap.fallback;

import com.example.configdemo.email.EmailSender;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MockFallbackConfig {

    @Bean
    @ConditionalOnMissingBean(EmailSender.class)
    EmailSender mockEmailSender() {
        return new MockEmailSender();
    }
}
