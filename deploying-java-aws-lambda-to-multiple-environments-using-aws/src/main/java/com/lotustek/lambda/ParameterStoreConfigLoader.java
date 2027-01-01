package com.lotustek.lambda;

import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.services.ssm.SsmClient;
import software.amazon.awssdk.services.ssm.model.GetParametersByPathRequest;
import software.amazon.awssdk.services.ssm.model.GetParametersByPathResponse;
import software.amazon.awssdk.services.ssm.model.Parameter;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class ParameterStoreConfigLoader {

    private static final Set<String> ALLOWED_ENVIRONMENTS = Set.of("dev", "staging", "prod");

    private final SsmClient ssmClient;
    private final String environment;
    private final String parameterPrefix;
    private final Duration cacheTtl;
    private final Clock clock;

    private AppConfig cachedConfig;
    private Instant expiresAt = Instant.EPOCH;

    public ParameterStoreConfigLoader(
            SsmClient ssmClient,
            String environment,
            String parameterPrefix,
            Duration cacheTtl,
            Clock clock) {
        this.ssmClient = Objects.requireNonNull(ssmClient, "ssmClient must not be null");
        this.environment = validateEnvironment(environment);
        this.parameterPrefix = normalizePrefix(parameterPrefix);
        this.cacheTtl = Objects.requireNonNull(cacheTtl, "cacheTtl must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public static SsmClient createDefaultSsmClient() {
        return SsmClient.builder()
                .httpClientBuilder(UrlConnectionHttpClient.builder())
                .build();
    }

    public synchronized AppConfig load() {
        Instant now = clock.instant();
        if (cachedConfig != null && now.isBefore(expiresAt)) {
            return cachedConfig;
        }

        Map<String, String> values = fetchParametersByPath();
        AppConfig fresh = new AppConfig(
                environment,
                requireParam(values, "db/host"),
                requireParam(values, "db/password"),
                parseMaxRetries(requireParam(values, "feature/maxRetries")));

        cachedConfig = fresh;
        expiresAt = now.plus(cacheTtl);
        return fresh;
    }

    private Map<String, String> fetchParametersByPath() {
        Map<String, String> values = new HashMap<>();
        String nextToken = null;

        do {
            GetParametersByPathRequest.Builder request = GetParametersByPathRequest.builder()
                    .path(parameterPrefix)
                    .recursive(true)
                    .withDecryption(true);
            if (nextToken != null) {
                request.nextToken(nextToken);
            }

            GetParametersByPathResponse response = ssmClient.getParametersByPath(request.build());
            for (Parameter parameter : response.parameters()) {
                if (parameter.name().startsWith(parameterPrefix)) {
                    String relativeKey = parameter.name().substring(parameterPrefix.length());
                    values.put(relativeKey, parameter.value());
                }
            }
            nextToken = response.nextToken();
        } while (nextToken != null && !nextToken.isEmpty());

        return values;
    }

    private String requireParam(Map<String, String> values, String relativeKey) {
        String value = values.get(relativeKey);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Missing required SSM parameter: " + parameterPrefix + relativeKey);
        }
        return value;
    }

    private int parseMaxRetries(String rawValue) {
        try {
            return Integer.parseInt(rawValue.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalStateException(
                    "Invalid integer for SSM parameter " + parameterPrefix + "feature/maxRetries", ex);
        }
    }

    private static String validateEnvironment(String env) {
        if (env == null || !ALLOWED_ENVIRONMENTS.contains(env)) {
            throw new IllegalArgumentException(
                    "APP_ENV must be one of " + ALLOWED_ENVIRONMENTS + ", got: " + env);
        }
        return env;
    }

    private static String normalizePrefix(String prefix) {
        if (prefix == null || prefix.isBlank()) {
            throw new IllegalArgumentException("PARAM_PREFIX must not be blank");
        }
        String normalized = prefix.startsWith("/") ? prefix : "/" + prefix;
        return normalized.endsWith("/") ? normalized : normalized + "/";
    }
}
