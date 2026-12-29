package com.example.traps.duplicate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;

@ExtendWith(OutputCaptureExtension.class)
class DuplicateBeanTest {

    record Newsletter(Mailer sender) {
    }

    @Configuration
    @ComponentScan(useDefaultFilters = false, includeFilters = @ComponentScan.Filter(
            type = FilterType.ASSIGNABLE_TYPE, classes = Mailer.class))
    static class SameName {

        @Bean
        Mailer mailer() {
            return new Mailer("smtp.example.com");
        }
    }

    @Configuration
    @ComponentScan(useDefaultFilters = false, includeFilters = @ComponentScan.Filter(
            type = FilterType.ASSIGNABLE_TYPE, classes = Mailer.class))
    static class DifferentName {

        @Bean
        Mailer smtpMailer() {
            return new Mailer("smtp.example.com");
        }

        @Bean
        Newsletter newsletter(Mailer sender) {
            return new Newsletter(sender);
        }
    }

    @Test
    void sameNameMeansTheBeanMethodSilentlyWins() {
        try (var context = app(SameName.class).run()) {
            assertThat(context.getBeansOfType(Mailer.class)).containsOnlyKeys("mailer");
            assertThat(context.getBean(Mailer.class).host()).isEqualTo("smtp.example.com");
        }
    }

    @Test
    void differentNameMeansTwoBeansAndAFailedStartup(CapturedOutput output) {
        assertThatThrownBy(() -> app(DifferentName.class).run());
        assertThat(output).contains("required a single bean, but 2 were found");
    }

    private SpringApplicationBuilder app(Class<?> config) {
        return new SpringApplicationBuilder(config).web(WebApplicationType.NONE);
    }
}
