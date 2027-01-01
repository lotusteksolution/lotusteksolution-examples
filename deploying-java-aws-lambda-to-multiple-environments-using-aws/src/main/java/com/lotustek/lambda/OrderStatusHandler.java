package com.lotustek.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import software.amazon.awssdk.services.ssm.model.SsmException;

import java.time.Clock;
import java.time.Duration;
import java.util.Map;

public class OrderStatusHandler
        implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

    private static final Map<String, String> JSON_HEADERS =
            Map.of("Content-Type", "application/json");

    private static volatile ParameterStoreConfigLoader sharedLoader;

    private final ParameterStoreConfigLoader configLoader;

    public OrderStatusHandler() {
        this(getOrCreateSharedLoader());
    }

    OrderStatusHandler(ParameterStoreConfigLoader configLoader) {
        this.configLoader = configLoader;
    }

    @Override
    public APIGatewayProxyResponseEvent handleRequest(
            APIGatewayProxyRequestEvent event, Context context) {
        try {
            AppConfig config = configLoader.load();
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(200)
                    .withHeaders(JSON_HEADERS)
                    .withBody(config.toSafeJson());
        } catch (IllegalStateException | SsmException ex) {
            if (context != null && context.getLogger() != null) {
                context.getLogger().log("Configuration error: " + ex.getMessage());
            }
            return new APIGatewayProxyResponseEvent()
                    .withStatusCode(500)
                    .withHeaders(JSON_HEADERS)
                    .withBody("{\"error\":\"Configuration unavailable\"}");
        }
    }

    private static ParameterStoreConfigLoader getOrCreateSharedLoader() {
        ParameterStoreConfigLoader loader = sharedLoader;
        if (loader == null) {
            synchronized (OrderStatusHandler.class) {
                loader = sharedLoader;
                if (loader == null) {
                    String env = System.getenv("APP_ENV");
                    String prefix = System.getenv("PARAM_PREFIX");
                    if (prefix == null || prefix.isBlank()) {
                        prefix = "/orders/" + env + "/";
                    }
                    long ttlSeconds = parseTtlSeconds(System.getenv("CACHE_TTL_SECONDS"));
                    loader = new ParameterStoreConfigLoader(
                            ParameterStoreConfigLoader.createDefaultSsmClient(),
                            env,
                            prefix,
                            Duration.ofSeconds(ttlSeconds),
                            Clock.systemUTC());
                    sharedLoader = loader;
                }
            }
        }
        return loader;
    }

    private static long parseTtlSeconds(String raw) {
        if (raw == null || raw.isBlank()) {
            return 300L;
        }
        return Long.parseLong(raw.trim());
    }
}
