package com.lotusteksolution.upgrade;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.properties.source.MutuallyExclusiveConfigurationPropertiesException;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ForwardedHeadersUpgradeTest {

    @Test
    void tomcatFailsStartupWhenWebServerStrategyUsesPrefix() {
        SpringApplication app = new SpringApplication(UpgradeDemoApplication.class);

        assertThatThrownBy(() -> app.run(
                "--server.port=0",
                "--server.request.header.forwarded.strategy=web-server",
                "--server.request.header.forwarded.use-prefix=true"
        ))
                .hasRootCauseInstanceOf(IllegalStateException.class)
                .hasRootCauseMessage("Tomcat does not support RFC 7239 or 'prefix' forwarded header");
    }

    @Test
    void settingBothOldAndNewForwardedStrategyFailsStartup() {
        SpringApplication app = new SpringApplication(UpgradeDemoApplication.class);

        assertThatThrownBy(() -> app.run(
                "--server.port=0",
                "--server.forward-headers-strategy=native",
                "--server.request.header.forwarded.strategy=web-server",
                "--server.request.header.forwarded.use-prefix=false"
        ))
                .hasRootCauseInstanceOf(MutuallyExclusiveConfigurationPropertiesException.class);
    }

    @Test
    void frameworkStrategyHonorsForwardedPrefixOnTomcat() {
        SpringApplication app = new SpringApplication(UpgradeDemoApplication.class);

        try (ConfigurableApplicationContext context = app.run(
                "--server.port=0",
                "--spring.properties.migrator.fail=on-warning",
                "--server.request.header.forwarded.strategy=framework",
                "--server.request.header.forwarded.use-prefix=true"
        )) {
            int port = context.getEnvironment().getProperty("local.server.port", Integer.class);
            RestClient client = RestClient.builder()
                    .baseUrl("http://localhost:" + port)
                    .build();

            @SuppressWarnings("unchecked")
            Map<String, Object> body = client.get()
                    .uri("/api/status")
                    .header("X-Forwarded-Proto", "https")
                    .header("X-Forwarded-Host", "api.example.com")
                    .header("X-Forwarded-Prefix", "/orders")
                    .retrieve()
                    .body(Map.class);

            assertThat(body).isNotNull();
            assertThat(body.get("publicUrl")).isEqualTo("https://api.example.com/orders/api/status");
            assertThat(body.get("rabbitHost")).isEqualTo("localhost");
            assertThat(body.get("rabbitPort")).isEqualTo(5672);
        }
    }
}
