package com.example.cloudconfig;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Configuration;

/** Shows which property key each import really creates. */
class PropertyKeysTest {

    private final FakeAws aws = new FakeAws()
            .parameter("/myapp/feature/newCheckout", "true")
            .parameter("/myapp/checkout/maxItems", "50")
            .secret("myapp/database/credentials", """
                    {"username": "dbuser", "password": "s3cret"}""")
            .secret("myapp/api-key", "plain-text-key");

    @AfterEach
    void stopAws() {
        aws.close();
    }

    @Test
    void theImportPathIsCutOffTheKey() {
        try (var app = start(NoValidation.class, "aws-parameterstore:/myapp/")) {
            assertThat(app.getEnvironment().getProperty("feature.newCheckout")).isEqualTo("true");
            assertThat(app.getEnvironment().getProperty("myapp.feature.newCheckout")).isNull();

            // The value is true in AWS, the app started, and the flag is off
            assertThat(app.getBean(LooseProperties.class).getFeature().isNewCheckout()).isFalse();
        }
    }

    @Test
    void aPrefixPutsItBack() {
        try (var app = start(Validated.class, "aws-parameterstore:/myapp/?prefix=myapp.")) {
            MyAppProperties properties = app.getBean(MyAppProperties.class);
            assertThat(properties.feature().newCheckout()).isTrue();
            assertThat(properties.checkout().maxItems()).isEqualTo(50);
        }
    }

    @Test
    void withoutTheLastSlashEveryKeyGetsAnExtraDot() {
        try (var app = start(NoValidation.class, "aws-parameterstore:/myapp?prefix=myapp.")) {
            assertThat(app.getEnvironment().getProperty("myapp..feature.newCheckout")).isEqualTo("true");

            // @ConfigurationProperties forgives the extra dot, @Value("${...}") does not
            assertThat(app.getBean(LooseProperties.class).getFeature().isNewCheckout()).isTrue();
            assertThat(app.getEnvironment().getProperty("myapp.feature.newCheckout")).isNull();
        }
    }

    @Test
    void aWrongPathDoesNotStopTheApp() {
        try (var app = start(NoValidation.class, "aws-parameterstore:/my-app/?prefix=myapp.")) {
            assertThat(app.isRunning()).isTrue();
            assertThat(app.getBean(LooseProperties.class).getFeature().isNewCheckout()).isFalse();
        }
    }

    @Test
    void validationTurnsAWrongPathIntoAStartupError() {
        assertThatThrownBy(() -> start(Validated.class, "aws-parameterstore:/my-app/?prefix=myapp."))
                .hasStackTraceContaining("Field error in object 'myapp' on field 'feature'");
    }

    @Test
    void aMissingSecretStopsTheAppUnlessItIsOptional() {
        assertThatThrownBy(() -> start(NoValidation.class, "aws-secretsmanager:myapp/typo"))
                .hasStackTraceContaining("ResourceNotFoundException");

        try (var app = start(NoValidation.class, "optional:aws-secretsmanager:myapp/typo")) {
            assertThat(app.isRunning()).isTrue();
        }
    }

    @Test
    void jsonSecretsBecomeOnePropertyPerKey() {
        try (var app = start(NoValidation.class, "aws-secretsmanager:myapp/database/credentials?prefix=db.")) {
            assertThat(app.getEnvironment().getProperty("db.username")).isEqualTo("dbuser");
            assertThat(app.getEnvironment().getProperty("db.password")).isEqualTo("s3cret");
        }
    }

    @Test
    void aPlainTextSecretIsNamedAfterItsLastSegment() {
        try (var app = start(NoValidation.class, "aws-secretsmanager:myapp/api-key?prefix=myapp.")) {
            assertThat(app.getEnvironment().getProperty("myapp.api-key")).isEqualTo("plain-text-key");
        }
    }

    private ConfigurableApplicationContext start(Class<?> config, String configImport) {
        return new SpringApplicationBuilder(config)
                .web(WebApplicationType.NONE)
                .run("--spring.config.name=none", // skip application.yaml, use only this import
                        "--spring.config.import=" + configImport,
                        "--spring.cloud.aws.endpoint=" + aws.url(),
                        "--spring.cloud.aws.region.static=us-east-1");
    }

    @Configuration
    @EnableConfigurationProperties(MyAppProperties.class)
    static class Validated {
    }

    @Configuration
    @EnableConfigurationProperties(LooseProperties.class)
    static class NoValidation {
    }

    /** The usual tutorial version: a primitive boolean and no validation. */
    @ConfigurationProperties("myapp")
    static class LooseProperties {

        private final Feature feature = new Feature();

        public Feature getFeature() {
            return feature;
        }

        static class Feature {

            private boolean newCheckout;

            public boolean isNewCheckout() {
                return newCheckout;
            }

            public void setNewCheckout(boolean newCheckout) {
                this.newCheckout = newCheckout;
            }
        }
    }
}
