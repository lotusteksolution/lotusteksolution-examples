package com.lotustek.lambda;

import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.ssm.SsmClient;
import software.amazon.awssdk.services.ssm.model.GetParametersByPathRequest;
import software.amazon.awssdk.services.ssm.model.GetParametersByPathResponse;
import software.amazon.awssdk.services.ssm.model.Parameter;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderStatusHandlerTest {

    @Test
    void loadsDevConfigurationWithoutLeakingSecret() {
        FakeSsmClient fakeSsm = new FakeSsmClient(Map.of(
                "/orders/dev/db/host", "dev-db.internal:5432/orders",
                "/orders/dev/db/password", "dev-super-secret-value",
                "/orders/dev/feature/maxRetries", "2",
                "/orders/prod/db/host", "prod-db.internal:5432/orders"));

        ParameterStoreConfigLoader loader = new ParameterStoreConfigLoader(
                fakeSsm, "dev", "/orders/dev/", Duration.ofMinutes(5), Clock.systemUTC());
        OrderStatusHandler handler = new OrderStatusHandler(loader);

        APIGatewayProxyResponseEvent response =
                handler.handleRequest(new APIGatewayProxyRequestEvent(), null);

        assertEquals(200, response.getStatusCode());
        assertEquals("application/json", response.getHeaders().get("Content-Type"));
        assertTrue(response.getBody().contains("\"environment\":\"dev\""));
        assertTrue(response.getBody().contains("\"dbHost\":\"dev-db.internal:5432/orders\""));
        assertTrue(response.getBody().contains("\"maxRetries\":2"));
        assertTrue(response.getBody().contains("\"credentialsLoaded\":true"));
        assertFalse(response.getBody().contains("dev-super-secret-value"));
        assertTrue(fakeSsm.lastRequest.withDecryption());
        assertTrue(fakeSsm.lastRequest.recursive());
    }

    @Test
    void deploysSameCodebaseToProdUsingProdPrefix() {
        FakeSsmClient fakeSsm = new FakeSsmClient(Map.of(
                "/orders/dev/db/host", "dev-db.internal:5432/orders",
                "/orders/dev/db/password", "dev-secret",
                "/orders/dev/feature/maxRetries", "2",
                "/orders/prod/db/host", "prod-db.internal:5432/orders",
                "/orders/prod/db/password", "prod-secret",
                "/orders/prod/feature/maxRetries", "5"));

        ParameterStoreConfigLoader loader = new ParameterStoreConfigLoader(
                fakeSsm, "prod", "/orders/prod/", Duration.ofMinutes(5), Clock.systemUTC());
        OrderStatusHandler handler = new OrderStatusHandler(loader);

        APIGatewayProxyResponseEvent response =
                handler.handleRequest(new APIGatewayProxyRequestEvent(), null);

        assertEquals(200, response.getStatusCode());
        assertTrue(response.getBody().contains("\"environment\":\"prod\""));
        assertTrue(response.getBody().contains("\"dbHost\":\"prod-db.internal:5432/orders\""));
        assertTrue(response.getBody().contains("\"maxRetries\":5"));
        assertFalse(response.getBody().contains("prod-secret"));
    }

    @Test
    void cachesParametersUntilTtlExpiresAndRefreshesRotatedValues() {
        MutableClock clock = new MutableClock(Instant.parse("2027-01-01T12:00:00Z"));
        FakeSsmClient fakeSsm = new FakeSsmClient(new LinkedHashMap<>(Map.of(
                "/orders/prod/db/host", "prod-db-1.internal:5432/orders",
                "/orders/prod/db/password", "initial-secret",
                "/orders/prod/feature/maxRetries", "3")));

        ParameterStoreConfigLoader loader = new ParameterStoreConfigLoader(
                fakeSsm, "prod", "/orders/prod/", Duration.ofMinutes(5), clock);
        OrderStatusHandler handler = new OrderStatusHandler(loader);

        handler.handleRequest(new APIGatewayProxyRequestEvent(), null);
        clock.advance(Duration.ofMinutes(4));
        handler.handleRequest(new APIGatewayProxyRequestEvent(), null);

        assertEquals(1, fakeSsm.callCount, "Warm invocation inside TTL should reuse cached config");

        fakeSsm.store.put("/orders/prod/db/host", "prod-db-2.internal:5432/orders");
        clock.advance(Duration.ofMinutes(2));

        APIGatewayProxyResponseEvent refreshed =
                handler.handleRequest(new APIGatewayProxyRequestEvent(), null);

        assertEquals(2, fakeSsm.callCount, "Expired TTL should trigger a fresh SSM fetch");
        assertTrue(refreshed.getBody().contains("prod-db-2.internal:5432/orders"));
    }

    @Test
    void collectsAllPagesWhenParameterStorePaginatesResults() {
        FakeSsmClient fakeSsm = new FakeSsmClient(Map.of(
                "/orders/staging/db/host", "staging-db.internal:5432/orders",
                "/orders/staging/db/password", "staging-secret",
                "/orders/staging/feature/maxRetries", "4"), 1);

        ParameterStoreConfigLoader loader = new ParameterStoreConfigLoader(
                fakeSsm, "staging", "/orders/staging/", Duration.ofMinutes(5), Clock.systemUTC());

        AppConfig config = loader.load();

        assertEquals(3, fakeSsm.callCount, "Should follow nextToken across all 3 single-item pages");
        assertEquals("staging-db.internal:5432/orders", config.dbHost());
        assertEquals(4, config.maxRetries());
        assertFalse(config.toString().contains("staging-secret"));
    }

    @Test
    void returns500WhenRequiredParameterIsMissing() {
        FakeSsmClient fakeSsm = new FakeSsmClient(Map.of(
                "/orders/prod/db/host", "prod-db.internal:5432/orders",
                "/orders/prod/feature/maxRetries", "5"));

        ParameterStoreConfigLoader loader = new ParameterStoreConfigLoader(
                fakeSsm, "prod", "/orders/prod/", Duration.ofMinutes(5), Clock.systemUTC());
        OrderStatusHandler handler = new OrderStatusHandler(loader);

        APIGatewayProxyResponseEvent response =
                handler.handleRequest(new APIGatewayProxyRequestEvent(), null);

        assertEquals(500, response.getStatusCode());
        assertEquals("{\"error\":\"Configuration unavailable\"}", response.getBody());
    }

    @Test
    void rejectsUnknownEnvironmentNameEarly() {
        FakeSsmClient fakeSsm = new FakeSsmClient(Map.of());

        assertThrows(IllegalArgumentException.class, () -> new ParameterStoreConfigLoader(
                fakeSsm, "production", "/orders/production/", Duration.ofMinutes(5), Clock.systemUTC()));
    }

    private static final class FakeSsmClient implements SsmClient {
        private final Map<String, String> store;
        private final int pageSize;
        private int callCount;
        private GetParametersByPathRequest lastRequest;

        FakeSsmClient(Map<String, String> initial) {
            this(initial, 10);
        }

        FakeSsmClient(Map<String, String> initial, int pageSize) {
            this.store = new LinkedHashMap<>(initial);
            this.pageSize = pageSize;
        }

        @Override
        public String serviceName() {
            return "ssm";
        }

        @Override
        public void close() {
        }

        @Override
        public GetParametersByPathResponse getParametersByPath(GetParametersByPathRequest request) {
            callCount++;
            lastRequest = request;

            List<Parameter> matching = store.entrySet().stream()
                    .filter(e -> e.getKey().startsWith(request.path()))
                    .sorted(Map.Entry.comparingByKey())
                    .map(e -> Parameter.builder().name(e.getKey()).value(e.getValue()).build())
                    .toList();

            int offset = request.nextToken() == null ? 0 : Integer.parseInt(request.nextToken());
            int end = Math.min(offset + pageSize, matching.size());
            List<Parameter> page = matching.subList(offset, end);
            String nextToken = end < matching.size() ? String.valueOf(end) : null;

            return GetParametersByPathResponse.builder()
                    .parameters(page)
                    .nextToken(nextToken)
                    .build();
        }
    }

    private static final class MutableClock extends Clock {
        private Instant current;

        MutableClock(Instant initial) {
            this.current = initial;
        }

        void advance(Duration delta) {
            current = current.plus(delta);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return current;
        }
    }
}
