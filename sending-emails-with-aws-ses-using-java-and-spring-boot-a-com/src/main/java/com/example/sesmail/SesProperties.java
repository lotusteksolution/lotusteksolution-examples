package com.example.sesmail;

import java.net.URI;
import java.time.Duration;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * @param configurationSet optional, needed to receive bounce and delivery events
 * @param endpoint         optional, only set in tests to point at a fake SES
 */
@Validated
@ConfigurationProperties("app.ses")
public record SesProperties(
        @NotBlank String region,
        @NotBlank String sender,
        String configurationSet,
        URI endpoint,
        @DefaultValue("10s") Duration attemptTimeout) {
}
