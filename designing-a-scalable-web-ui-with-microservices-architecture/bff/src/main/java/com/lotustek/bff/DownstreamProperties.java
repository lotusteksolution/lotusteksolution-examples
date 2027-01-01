package com.lotustek.bff;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bff.services")
public record DownstreamProperties(
        String catalogUrl,
        String inventoryUrl,
        String reviewsUrl,
        Duration connectTimeout,
        Duration readTimeout) {

    public DownstreamProperties {
        if (connectTimeout == null) {
            connectTimeout = Duration.ofMillis(300);
        }
        if (readTimeout == null) {
            readTimeout = Duration.ofMillis(500);
        }
    }
}
