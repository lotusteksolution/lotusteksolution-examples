package com.lotusteksolution.aiobs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sun.net.httpserver.HttpServer;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import io.opentelemetry.sdk.trace.SpanProcessor;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.micrometer.metrics.test.autoconfigure.AutoConfigureMetrics;
import org.springframework.boot.micrometer.tracing.test.autoconfigure.AutoConfigureTracing;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "management.otlp.metrics.export.enabled=false",
                "management.tracing.export.otlp.enabled=false",
                "management.logging.export.otlp.enabled=false",
                "management.tracing.sampling.probability=1.0"
        })
@AutoConfigureMetrics
@AutoConfigureTracing
class SentimentObservabilityTest {

    private static HttpServer fakeOpenAiServer;
    private static final AtomicReference<String> LAST_TRACEPARENT = new AtomicReference<>();

    @LocalServerPort
    private int port;

    @Autowired
    private MeterRegistry meterRegistry;

    @Autowired
    private InMemorySpanExporter spanExporter;

    @BeforeAll
    static void startFakeOpenAiServer() throws IOException {
        fakeOpenAiServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        fakeOpenAiServer.createContext("/v1/chat/completions", exchange -> {
            LAST_TRACEPARENT.set(exchange.getRequestHeaders().getFirst("traceparent"));
            String responseJson = """
                    {
                      "id": "chatcmpl-test-123",
                      "object": "chat.completion",
                      "created": 1735689600,
                      "model": "gpt-4o-mini-2024-07-18",
                      "choices": [
                        {
                          "index": 0,
                          "message": {
                            "role": "assistant",
                            "content": "{\\"label\\":\\"POSITIVE\\",\\"confidence\\":0.94,\\"summary\\":\\"Customer praised fast onboarding.\\"}"
                          },
                          "finish_reason": "stop"
                        }
                      ],
                      "usage": {
                        "prompt_tokens": 42,
                        "completion_tokens": 18,
                        "total_tokens": 60
                      }
                    }
                    """;
            byte[] body = responseJson.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        fakeOpenAiServer.start();
    }

    @AfterAll
    static void stopFakeOpenAiServer() {
        if (fakeOpenAiServer != null) {
            fakeOpenAiServer.stop(0);
        }
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.ai.openai.base-url",
                () -> "http://127.0.0.1:" + fakeOpenAiServer.getAddress().getPort() + "/v1");
        registry.add("spring.ai.openai.api-key", () -> "test-key");
    }

    @BeforeEach
    void resetState() {
        this.spanExporter.reset();
        LAST_TRACEPARENT.set(null);
    }

    @Test
    void recordsAiMetricsTokenUsagePrometheusOutputAndLinkedSpans() {
        RestClient client = RestClient.builder()
                .baseUrl("http://127.0.0.1:" + this.port)
                .build();

        ResponseEntity<SentimentResult> response = client.post()
                .uri("/api/sentiment")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new SentimentRequest("Setup took five minutes and works great.", "support"))
                .retrieve()
                .toEntity(SentimentResult.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().label()).isEqualTo("POSITIVE");
        assertThat(response.getBody().confidence()).isEqualTo(0.94);

        String traceId = response.getHeaders().getFirst("X-Trace-Id");
        assertThat(traceId).isNotBlank();
        assertThat(LAST_TRACEPARENT.get()).contains(traceId);

        // 1. Built-in Spring AI timers + custom ObservationFilter tag
        Timer chatClientTimer = this.meterRegistry.find("spring.ai.chat.client")
                .tag("app.feature", "sentiment")
                .timer();
        assertThat(chatClientTimer).isNotNull();
        assertThat(chatClientTimer.count()).isGreaterThanOrEqualTo(1);

        Timer modelTimer = this.meterRegistry.find("gen_ai.client.operation")
                .tag("gen_ai.system", "openai")
                .tag("app.feature", "sentiment")
                .timer();
        assertThat(modelTimer).isNotNull();
        assertThat(modelTimer.count()).isGreaterThanOrEqualTo(1);

        // 2. Built-in token usage counters (input, output, total)
        Counter inputTokens = this.meterRegistry.find("gen_ai.client.token.usage")
                .tag("gen_ai.token.type", "input")
                .counter();
        Counter outputTokens = this.meterRegistry.find("gen_ai.client.token.usage")
                .tag("gen_ai.token.type", "output")
                .counter();
        Counter totalTokens = this.meterRegistry.find("gen_ai.client.token.usage")
                .tag("gen_ai.token.type", "total")
                .counter();

        assertThat(inputTokens).isNotNull();
        assertThat(outputTokens).isNotNull();
        assertThat(totalTokens).isNotNull();
        assertThat(inputTokens.count()).isGreaterThanOrEqualTo(42.0);
        assertThat(outputTokens.count()).isGreaterThanOrEqualTo(18.0);
        assertThat(totalTokens.count()).isEqualTo(inputTokens.count() + outputTokens.count());

        // 3. Custom business observation & prediction counter
        Timer sentimentTimer = this.meterRegistry.find("sentiment.analysis")
                .tag("channel", "support")
                .timer();
        assertThat(sentimentTimer).isNotNull();
        assertThat(sentimentTimer.count()).isGreaterThanOrEqualTo(1);
        assertThat(sentimentTimer.getId().getTag("text.length")).isNull();

        Counter predictionCounter = this.meterRegistry.find("sentiment.predictions")
                .tag("channel", "support")
                .tag("label", "POSITIVE")
                .counter();
        assertThat(predictionCounter).isNotNull();
        assertThat(predictionCounter.count()).isGreaterThanOrEqualTo(1.0);

        // 4. Prometheus endpoint exposes histogram buckets and AI metrics
        String prometheusPayload = client.get()
                .uri("/actuator/prometheus")
                .retrieve()
                .body(String.class);

        assertThat(prometheusPayload)
                .contains("spring_ai_chat_client_seconds_count")
                .contains("gen_ai_client_operation_seconds_bucket")
                .contains("gen_ai_client_token_usage_total")
                .contains("sentiment_analysis_seconds_count")
                .contains("sentiment_predictions_total");

        // 5. OpenTelemetry spans share one traceId and carry high-cardinality attributes
        List<SpanData> traceSpans = this.spanExporter.getFinishedSpanItems().stream()
                .filter(span -> traceId.equals(span.getTraceId()))
                .toList();

        assertThat(traceSpans)
                .extracting(SpanData::getName)
                .contains(
                        "http post /api/sentiment",
                        "sentiment.analysis",
                        "spring_ai chat_client",
                        "chat gpt-4o-mini",
                        "POST");

        assertThat(traceSpans)
                .anySatisfy(span -> {
                    assertThat(span.getName()).isEqualTo("sentiment.analysis");
                    assertThat(span.getAttributes().get(AttributeKey.stringKey("text.length")))
                            .isEqualTo("40");
                });

        assertThat(traceSpans)
                .anySatisfy(span -> {
                    assertThat(span.getName()).isEqualTo("chat gpt-4o-mini");
                    assertThat(span.getAttributes().get(AttributeKey.stringKey("gen_ai.usage.input_tokens")))
                            .isEqualTo("42");
                    assertThat(span.getAttributes().get(AttributeKey.stringKey("gen_ai.usage.output_tokens")))
                            .isEqualTo("18");
                });
    }

    @Test
    void normalizesUnknownChannelAndRejectsBlankTextWithoutCallingModel() {
        RestClient client = RestClient.builder()
                .baseUrl("http://127.0.0.1:" + this.port)
                .build();

        // Unknown channel collapses to "other" so metric cardinality stays bounded
        ResponseEntity<SentimentResult> ok = client.post()
                .uri("/api/sentiment")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new SentimentRequest("Fast delivery!", "custom-tenant-99182"))
                .retrieve()
                .toEntity(SentimentResult.class);

        assertThat(ok.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(this.meterRegistry.find("sentiment.analysis")
                .tag("channel", "other")
                .timer()).isNotNull();
        assertThat(this.meterRegistry.find("sentiment.analysis")
                .tag("channel", "custom-tenant-99182")
                .timer()).isNull();

        // Blank text returns 400 before invoking the AI model
        double callsBefore = this.meterRegistry.find("gen_ai.client.operation").timer().count();

        assertThatThrownBy(() -> client.post()
                .uri("/api/sentiment")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new SentimentRequest("   ", "web"))
                .retrieve()
                .toBodilessEntity())
                .isInstanceOf(HttpClientErrorException.BadRequest.class);

        double callsAfter = this.meterRegistry.find("gen_ai.client.operation").timer().count();
        assertThat(callsAfter).isEqualTo(callsBefore);
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class InMemoryTracingConfig {

        @Bean
        InMemorySpanExporter inMemorySpanExporter() {
            return InMemorySpanExporter.create();
        }

        @Bean
        SpanProcessor inMemorySpanProcessor(InMemorySpanExporter exporter) {
            return SimpleSpanProcessor.create(exporter);
        }
    }
}
