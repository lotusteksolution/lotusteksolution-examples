package com.lotusteksolution.upgrade;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.context.ConfigurableApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PropertiesMigratorGuardTest {

    @Test
    void cleanConfigStartsWithFailOnWarning() {
        SpringApplication app = nonWebApp();

        try (ConfigurableApplicationContext context = app.run(
                "--spring.properties.migrator.fail=on-warning"
        )) {
            assertThat(context.isRunning()).isTrue();
        }
    }

    @Test
    void failOnWarningRejectsRenamedBoot42Property() {
        SpringApplication app = nonWebApp();

        assertThatThrownBy(() -> app.run(
                "--spring.properties.migrator.fail=on-warning",
                "--server.tomcat.use-relative-redirects=false"
        ))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Found configuration keys that need to be migrated");
    }

    @Test
    void failOnErrorAllowsRenamedKeyWithCompatibleReplacement() {
        SpringApplication app = nonWebApp();

        // Removed in 4.1, but the migrator still remaps it as a warning because
        // logging.logback.rollingpolicy.max-file-size is type-compatible.
        try (ConfigurableApplicationContext context = app.run(
                "--spring.properties.migrator.fail=on-error",
                "--logging.file.max-size=10MB"
        )) {
            assertThat(context.isRunning()).isTrue();
        }
    }

    @Test
    void failOnErrorRejectsIncompatibleOrRemovedProperty() {
        SpringApplication app = nonWebApp();

        assertThatThrownBy(() -> app.run(
                "--spring.properties.migrator.fail=on-error",
                "--management.metrics.observations.ignored-meters=http.server.requests"
        ))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Found configuration keys that need to be migrated");
    }

    @Test
    void failOnErrorRejectsLegacyForwardHeadersStrategy() {
        SpringApplication app = nonWebApp();

        // Fails under on-error too because the new strategy enum is an incompatible target type.
        assertThatThrownBy(() -> app.run(
                "--spring.properties.migrator.fail=on-error",
                "--server.forward-headers-strategy=native"
        ))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Found configuration keys that need to be migrated");
    }

    private SpringApplication nonWebApp() {
        SpringApplication app = new SpringApplication(UpgradeDemoApplication.class);
        app.setWebApplicationType(WebApplicationType.NONE);
        return app;
    }
}
