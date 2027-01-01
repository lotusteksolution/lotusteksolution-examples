package com.lotusteksolution.profiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.config.InactiveConfigDataAccessException;
import org.springframework.boot.context.config.InvalidConfigDataPropertyException;
import org.springframework.context.ConfigurableApplicationContext;

class ProfilePrecedenceAndValidationTest {

    @Test
    void lastActiveProfileWinsAcrossSeparateFiles() {
        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(ProfileDemoApplication.class)
                .profiles("prod", "eu")
                .run()) {
            AppSettings settings = ctx.getBean(AppSettings.class);
            assertThat(settings.storageBucket()).isEqualTo("s3://reports-prod-eu-central");
            assertThat(settings.poolSize()).isEqualTo(30);
        }

        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(ProfileDemoApplication.class)
                .profiles("eu", "prod")
                .run()) {
            AppSettings settings = ctx.getBean(AppSettings.class);
            assertThat(settings.storageBucket()).isEqualTo("s3://reports-prod-us-east");
        }
    }

    @Test
    void multiDocumentOnProfileExpressionMatchesCombinedProfiles() {
        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(ProfileDemoApplication.class)
                .profiles("dev", "debug-sql")
                .run()) {
            AppSettings settings = ctx.getBean(AppSettings.class);
            assertThat(settings.environment()).isEqualTo("dev");
            assertThat(settings.poolSize()).isEqualTo(2);
            assertThat(settings.verboseLogging()).isTrue();
        }
    }

    @Test
    void programmaticAdditionalProfilesActivateBeforeContextRefresh() {
        try (ConfigurableApplicationContext ctx = ProfileDemoApplication
                .withAdditionalProfiles("staging")
                .run()) {
            AppSettings settings = ctx.getBean(AppSettings.class);
            assertThat(settings.environment()).isEqualTo("staging");
            assertThat(settings.poolSize()).isEqualTo(12);
            assertThat(settings.storageBucket()).isEqualTo("s3://reports-staging");
        }
    }

    @Test
    void commandLineArgumentOverridesProfileSpecificFile() {
        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(ProfileDemoApplication.class)
                .run("--spring.profiles.active=prod", "--app.pool-size=99")) {
            AppSettings settings = ctx.getBean(AppSettings.class);
            assertThat(settings.poolSize()).isEqualTo(99);
            assertThat(settings.environment()).isEqualTo("prod");
        }
    }

    @Test
    void legacySpringProfilesYamlKeyThrowsInvalidConfigDataPropertyException() {
        SpringApplicationBuilder builder = new SpringApplicationBuilder(ProfileDemoApplication.class)
                .properties("spring.config.location=classpath:/broken/legacy-spring-profiles.yml");

        assertThatThrownBy(() -> builder.run("--spring.profiles.active=dev"))
                .isInstanceOf(InvalidConfigDataPropertyException.class)
                .hasMessageContaining("spring.profiles");
    }

    @Test
    void activatingProfileInsideProfileSpecificFileThrowsInvalidConfigDataPropertyException() {
        SpringApplicationBuilder builder = new SpringApplicationBuilder(ProfileDemoApplication.class)
                .properties("spring.config.location=classpath:/broken-dir/");

        assertThatThrownBy(() -> builder.run("--spring.profiles.active=prod"))
                .isInstanceOf(InvalidConfigDataPropertyException.class)
                .hasMessageContaining("spring.profiles.active");
    }

    @Test
    void includingProfileInsideOnProfileDocumentThrowsInactiveConfigDataAccessException() {
        SpringApplicationBuilder builder = new SpringApplicationBuilder(ProfileDemoApplication.class)
                .properties("spring.config.location=classpath:/broken/nested-activation.yml");

        assertThatThrownBy(() -> builder.run("--spring.profiles.active=prod"))
                .isInstanceOf(InactiveConfigDataAccessException.class)
                .hasMessageContaining("spring.profiles.include");
    }

    @Test
    void invalidProfileNameIsRejectedUnlessValidationIsDisabled() {
        assertThatThrownBy(() -> new SpringApplicationBuilder(ProfileDemoApplication.class)
                .run("--spring.profiles.active=_dev"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("spring.profiles.active")
                .hasRootCauseMessage("Profile '_dev' must start and end with a letter or digit");

        try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(ProfileDemoApplication.class)
                .run("--spring.profiles.validate=false", "--spring.profiles.active=_dev")) {
            ProfileInspector inspector = ctx.getBean(ProfileInspector.class);
            assertThat(inspector.activeProfiles()).containsExactly("_dev");
        }
    }
}
