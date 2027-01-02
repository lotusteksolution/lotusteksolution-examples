package com.lotusteksolution.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

class StatelessMcpServerTest {

    private static final String PROTOCOL_VERSION = "2026-07-28";
    private static final String SHARED_SECRET = "cluster-shared-secret-key-at-least-32-bytes";

    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static ConfigurableApplicationContext instanceA;
    private static ConfigurableApplicationContext instanceB;
    private static int portA;
    private static int portB;

    @BeforeAll
    static void startTwoIndependentInstances() {
        instanceA = startInstance("instance-a", SHARED_SECRET);
        instanceB = startInstance("instance-b", SHARED_SECRET);
        portA = ((WebServerApplicationContext) instanceA).getWebServer().getPort();
        portB = ((WebServerApplicationContext) instanceB).getWebServer().getPort();
    }

    @AfterAll
    static void stopInstances() {
        if (instanceA != null) {
            instanceA.close();
        }
        if (instanceB != null) {
            instanceB.close();
        }
    }

    private static ConfigurableApplicationContext startInstance(String instanceId, String secret) {
        return new SpringApplicationBuilder(StatelessMcpServerApplication.class)
                .run(
                        "--server.port=0",
                        "--app.instance-id=" + instanceId,
                        "--spring.ai.mcp.server.modern.request-state-secret=" + secret
                );
    }

    @Test
    void servesRequestsAcrossTwoInstancesWithoutHandshakeOrSessionId() throws Exception {
        // 1. Discover on Instance A — no initialize handshake, no Mcp-Session-Id header
        HttpResponse<String> discoverResponse = postMcp(portA, "server/discover", null, Map.of(), Map.of());
        assertThat(discoverResponse.statusCode()).isEqualTo(200);
        assertThat(discoverResponse.headers().firstValue("Mcp-Session-Id")).isEmpty();

        JsonNode discoverJson = MAPPER.readTree(discoverResponse.body());
        assertThat(discoverJson.at("/result/resultType").asString()).isEqualTo("complete");
        assertThat(discoverJson.at("/result/supportedVersions").toString()).contains(PROTOCOL_VERSION);
        assertThat(discoverJson.at("/result/ttlMs").asLong()).isEqualTo(60_000L);
        assertThat(discoverJson.at("/result/cacheScope").asString()).isEqualTo("public");

        // 2. List tools directly on Instance B, which never saw server/discover or initialize
        HttpResponse<String> listResponse = postMcp(portB, "tools/list", null, Map.of(), Map.of());
        assertThat(listResponse.statusCode()).isEqualTo(200);
        assertThat(listResponse.headers().firstValue("Mcp-Session-Id")).isEmpty();

        JsonNode listJson = MAPPER.readTree(listResponse.body());
        List<String> toolNames = listJson.at("/result/tools").valueStream()
                .map(node -> node.get("name").asString())
                .toList();
        assertThat(toolNames).contains("lookup_order", "cancel_order");

        // 3. Call lookup_order on Instance A, then on Instance B, with zero session state
        HttpResponse<String> callA = postMcp(
                portA,
                "tools/call",
                "lookup_order",
                Map.of("name", "lookup_order", "arguments", Map.of("orderId", "ORD-1001")),
                Map.of());
        assertThat(callA.statusCode()).isEqualTo(200);
        assertThat(callA.headers().firstValue("Mcp-Session-Id")).isEmpty();
        String textA = MAPPER.readTree(callA.body()).at("/result/content/0/text").asString();
        assertThat(textA).contains("ORD-1001", "SHIPPED", "instance-a");

        HttpResponse<String> callB = postMcp(
                portB,
                "tools/call",
                "lookup_order",
                Map.of("name", "lookup_order", "arguments", Map.of("orderId", "ORD-1002")),
                Map.of());
        assertThat(callB.statusCode()).isEqualTo(200);
        assertThat(callB.headers().firstValue("Mcp-Session-Id")).isEmpty();
        String textB = MAPPER.readTree(callB.body()).at("/result/content/0/text").asString();
        assertThat(textB).contains("ORD-1002", "PROCESSING", "instance-b");
    }

    @Test
    void multiRoundTripElicitationHopsFromInstanceAToInstanceB() throws Exception {
        Map<String, Object> capabilities = Map.of("elicitation", Map.of("form", Map.of()));

        // Round 1 lands on Instance A -> returns InputRequiredResult with a sealed requestState
        HttpResponse<String> round1 = postMcp(
                portA,
                "tools/call",
                "cancel_order",
                Map.of("name", "cancel_order", "arguments", Map.of("orderId", "ORD-1002")),
                capabilities);
        assertThat(round1.statusCode()).isEqualTo(200);

        JsonNode round1Json = MAPPER.readTree(round1.body());
        assertThat(round1Json.at("/result/resultType").asString()).isEqualTo("input_required");
        String requestState = round1Json.at("/result/requestState").asString();
        assertThat(requestState).isNotBlank();
        assertThat(round1Json.at("/result/inputRequests/confirm/params/message").asString())
                .contains("ORD-1002");

        // Round 2 lands on Instance B -> verifies sealed requestState using the shared secret
        Map<String, Object> retryParams = new LinkedHashMap<>();
        retryParams.put("name", "cancel_order");
        retryParams.put("arguments", Map.of("orderId", "ORD-1002"));
        retryParams.put("requestState", requestState);
        retryParams.put("inputResponses", Map.of(
                "confirm", Map.of("action", "accept", "content", Map.of("ok", true))
        ));

        HttpResponse<String> round2 = postMcp(portB, "tools/call", "cancel_order", retryParams, capabilities);
        assertThat(round2.statusCode()).isEqualTo(200);

        JsonNode round2Json = MAPPER.readTree(round2.body());
        assertThat(round2Json.at("/result/resultType").asString()).isEqualTo("complete");
        assertThat(round2Json.at("/result/content/0/text").asString())
                .isEqualTo("Cancelled ORD-1002 on instance-b");
    }

    @Test
    void mismatchedRequestStateSecretBreaksCrossInstanceRetry() throws Exception {
        Map<String, Object> capabilities = Map.of("elicitation", Map.of("form", Map.of()));

        HttpResponse<String> round1 = postMcp(
                portA,
                "tools/call",
                "cancel_order",
                Map.of("name", "cancel_order", "arguments", Map.of("orderId", "ORD-1002")),
                capabilities);
        String requestState = MAPPER.readTree(round1.body()).at("/result/requestState").asString();

        try (ConfigurableApplicationContext instanceC =
                     startInstance("instance-c", "different-secret-key-at-least-32-bytes-long")) {
            int portC = ((WebServerApplicationContext) instanceC).getWebServer().getPort();

            Map<String, Object> retryParams = new LinkedHashMap<>();
            retryParams.put("name", "cancel_order");
            retryParams.put("arguments", Map.of("orderId", "ORD-1002"));
            retryParams.put("requestState", requestState);
            retryParams.put("inputResponses", Map.of(
                    "confirm", Map.of("action", "accept", "content", Map.of("ok", true))
            ));

            HttpResponse<String> failedRetry = postMcp(portC, "tools/call", "cancel_order", retryParams, capabilities);
            JsonNode errorJson = MAPPER.readTree(failedRetry.body());
            assertThat(errorJson.at("/error/code").asInt()).isEqualTo(-32602);
            assertThat(errorJson.at("/error/message").asString()).contains("requestState");
        }
    }

    @Test
    void rejectsHeaderMismatchAndUntrustedOrigin() throws Exception {
        // 1. Header/body mismatch -> JSON-RPC error -32020
        String body = MAPPER.writeValueAsString(buildPayload(
                "tools/call",
                Map.of("name", "lookup_order", "arguments", Map.of("orderId", "ORD-1001")),
                Map.of()));
        HttpRequest mismatchReq = HttpRequest.newBuilder(URI.create("http://localhost:" + portA + "/mcp"))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json, text/event-stream")
                .header("MCP-Protocol-Version", PROTOCOL_VERSION)
                .header("Mcp-Method", "tools/call")
                .header("Mcp-Name", "wrong_tool_name")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> mismatchRes = HTTP.send(mismatchReq, HttpResponse.BodyHandlers.ofString());
        JsonNode mismatchJson = MAPPER.readTree(mismatchRes.body());
        assertThat(mismatchJson.at("/error/code").asInt()).isEqualTo(-32020);

        // 2. Untrusted Origin header -> HTTP 403 Forbidden (DNS rebinding guard)
        HttpRequest originReq = HttpRequest.newBuilder(URI.create("http://localhost:" + portA + "/mcp"))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json, text/event-stream")
                .header("MCP-Protocol-Version", PROTOCOL_VERSION)
                .header("Mcp-Method", "tools/list")
                .header("Origin", "https://untrusted.example")
                .POST(HttpRequest.BodyPublishers.ofString(
                        MAPPER.writeValueAsString(buildPayload("tools/list", Map.of(), Map.of()))))
                .build();

        HttpResponse<String> originRes = HTTP.send(originReq, HttpResponse.BodyHandlers.ofString());
        assertThat(originRes.statusCode()).isEqualTo(403);
    }

    @Test
    void omittingProtocolPropertyFallsBackToDeprecatedSseNotModernMcp() throws Exception {
        // Without spring.ai.mcp.server.protocol set, WebMVC starter defaults to SSE (/sse), so POST /mcp is 404
        try (ConfigurableApplicationContext defaultServer = new SpringApplicationBuilder(StatelessMcpServerApplication.class)
                .properties(
                        "spring.config.name=absent-config",
                        "server.port=0"
                )
                .run()) {
            int defaultPort = ((WebServerApplicationContext) defaultServer).getWebServer().getPort();
            HttpResponse<String> response = postMcp(defaultPort, "server/discover", null, Map.of(), Map.of());
            assertThat(response.statusCode()).isEqualTo(404);
        }
    }

    private static HttpResponse<String> postMcp(
            int port,
            String method,
            String mcpName,
            Map<String, Object> params,
            Map<String, Object> capabilities) throws Exception {
        String body = MAPPER.writeValueAsString(buildPayload(method, params, capabilities));
        HttpRequest.Builder req = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/mcp"))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json, text/event-stream")
                .header("MCP-Protocol-Version", PROTOCOL_VERSION)
                .header("Mcp-Method", method);
        if (mcpName != null) {
            req.header("Mcp-Name", mcpName);
        }
        return HTTP.send(req.POST(HttpRequest.BodyPublishers.ofString(body)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private static Map<String, Object> buildPayload(
            String method, Map<String, Object> params, Map<String, Object> capabilities) {
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("io.modelcontextprotocol/protocolVersion", PROTOCOL_VERSION);
        meta.put("io.modelcontextprotocol/clientCapabilities", capabilities);
        meta.put("io.modelcontextprotocol/clientInfo", Map.of("name", "test-client", "version", "1.0.0"));

        Map<String, Object> paramsWithMeta = new LinkedHashMap<>(params);
        paramsWithMeta.put("_meta", meta);

        Map<String, Object> request = new LinkedHashMap<>();
        request.put("jsonrpc", "2.0");
        request.put("id", 1);
        request.put("method", method);
        request.put("params", paramsWithMeta);
        return request;
    }
}
