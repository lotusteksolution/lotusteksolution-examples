package com.lotusteksolution.profiles;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppSettings(
        String environment,
        String databaseUrl,
        int poolSize,
        String storageBucket,
        boolean verboseLogging
) {
}
