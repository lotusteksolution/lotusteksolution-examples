package com.example.traps.value;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.PropertyPlaceholderAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.stereotype.Component;

class ValueInConstructorTest {

    @Component
    static class BrokenBanner {

        @Value("${app.greeting.message}")
        private String message;

        private final String banner;

        BrokenBanner() {
            this.banner = "*** " + message + " ***";
        }
    }

    @Component
    static class FixedBanner {

        private final String banner;

        FixedBanner(@Value("${app.greeting.message}") String message) {
            this.banner = "*** " + message + " ***";
        }
    }

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(PropertyPlaceholderAutoConfiguration.class));

    @Test
    void fieldIsStillNullInsideTheConstructor() {
        runner.withPropertyValues("app.greeting.message=Hello")
                .withBean(BrokenBanner.class)
                .run(context -> {
                    BrokenBanner bean = context.getBean(BrokenBanner.class);
                    assertThat(bean.banner).isEqualTo("*** null ***");
                    assertThat(bean.message).isEqualTo("Hello");
                });
    }

    @Test
    void constructorParameterIsReady() {
        runner.withPropertyValues("app.greeting.message=Hello")
                .withBean(FixedBanner.class)
                .run(context -> assertThat(context.getBean(FixedBanner.class).banner)
                        .isEqualTo("*** Hello ***"));
    }

    @Test
    void missingPropertyWithoutDefaultStopsStartup() {
        runner.withBean(FixedBanner.class)
                .run(context -> assertThat(context).getFailure()
                        .rootCause()
                        .hasMessageContaining("Could not resolve placeholder 'app.greeting.message'"));
    }
}
