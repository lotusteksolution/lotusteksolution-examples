package com.example.trap.source;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

class PropertySourceTrapTest {

    @Configuration
    @PropertySource("classpath:billing.properties")
    static class WithPropertySource {
    }

    @Configuration
    static class WithoutPropertySource {
    }

    private static String billingFrom(Class<?> config, String... args) {
        try (var context = SpringApplication.run(config, args)) {
            return context.getEnvironment().getProperty("billing.from");
        }
    }

    @Test
    void propertySourceIgnoresTheProfileFile() {
        assertThat(billingFrom(WithPropertySource.class, "--spring.profiles.active=prod"))
                .isEqualTo("base@example.com");
    }

    @Test
    void configImportReadsTheProfileFile() {
        assertThat(billingFrom(WithoutPropertySource.class, "--spring.profiles.active=prod",
                "--spring.config.import=classpath:billing.properties"))
                .isEqualTo("prod@example.com");
    }

    // shop.properties plays the role of application.properties: billing.from=shop@example.com
    @Test
    void propertySourceLosesToApplicationProperties() {
        assertThat(billingFrom(WithPropertySource.class, "--spring.config.name=shop"))
                .isEqualTo("shop@example.com");
    }

    // shop-import.properties sets the same key and also imports billing.properties
    @Test
    void importedFileBeatsTheFileThatImportsIt() {
        assertThat(billingFrom(WithoutPropertySource.class, "--spring.config.name=shop-import"))
                .isEqualTo("base@example.com");
    }
}
