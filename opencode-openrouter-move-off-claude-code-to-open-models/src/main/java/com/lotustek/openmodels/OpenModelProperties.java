package com.lotustek.openmodels;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * One OpenAI-compatible endpoint: OpenRouter, a local llama.cpp server, or anything else
 * that serves /v1/chat/completions.
 */
@ConfigurationProperties(prefix = "openmodel")
public record OpenModelProperties(
        String baseUrl,
        String apiKey,
        String model,
        Routing routing) {

    /** OpenRouter provider routing. Leave null for local servers. */
    public record Routing(boolean zdr, String dataCollection) {
    }

    public boolean hasApiKey() {
        return apiKey != null && !apiKey.isBlank();
    }
}
