package com.example.trap.condition;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.configdemo.email.EmailSender;
import com.example.trap.fallback.MockEmailSender;
import com.example.trap.fallback.MockFallbackConfig;
import com.example.trap.fallback.RealEmailSender;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

class ConditionTrapTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner();

    @Configuration
    static class DigestConfig {

        @Bean
        @ConditionalOnProperty("email.digest.enabled")
        String looseDigest() {
            return "on";
        }

        @Bean
        @ConditionalOnBooleanProperty("email.digest.enabled")
        String strictDigest() {
            return "on";
        }
    }

    @Test
    void offCountsAsOnWithoutHavingValue() {
        runner.withUserConfiguration(DigestConfig.class)
                .withPropertyValues("email.digest.enabled=off")
                .run(context -> assertThat(context)
                        .hasBean("looseDigest")
                        .doesNotHaveBean("strictDigest"));
    }

    @Configuration
    static class RealSenderConfig {

        @Bean
        EmailSender realEmailSender() {
            return new RealEmailSender();
        }
    }

    @Test
    void missingBeanCheckedTooEarlyGivesTwoSenders() {
        runner.withUserConfiguration(MockFallbackConfig.class, RealSenderConfig.class)
                .run(context -> assertThat(context.getBeansOfType(EmailSender.class)).hasSize(2));
    }

    @Test
    void missingBeanCheckedLateBacksOff() {
        runner.withUserConfiguration(RealSenderConfig.class, MockFallbackConfig.class)
                .run(context -> assertThat(context).hasSingleBean(RealEmailSender.class)
                        .doesNotHaveBean(MockEmailSender.class));
    }

    @Test
    void autoConfigurationIsAlwaysCheckedLate() {
        runner.withConfiguration(AutoConfigurations.of(MockFallbackConfig.class))
                .withUserConfiguration(RealSenderConfig.class)
                .run(context -> assertThat(context).hasSingleBean(RealEmailSender.class)
                        .doesNotHaveBean(MockEmailSender.class));
    }
}
