package com.example;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.example.FakeZipkin.Span;
import com.example.orders.OrderServiceApplication;
import com.example.stock.StockServiceApplication;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;

/** Starts both services on real ports and checks what they send to Zipkin. */
@ExtendWith(OutputCaptureExtension.class)
class DistributedTracingTest {

    static FakeZipkin zipkin;
    static ConfigurableApplicationContext stock;
    static ConfigurableApplicationContext orders;

    @BeforeAll
    static void startServices() throws Exception {
        zipkin = new FakeZipkin();
        stock = start(StockServiceApplication.class, "stock");
        orders = start(OrderServiceApplication.class, "orders",
                "--stock.url=http://localhost:" + port(stock));
    }

    @AfterAll
    static void stopServices() {
        orders.close();
        stock.close();
        zipkin.close();
    }

    @BeforeEach
    void forgetOldSpans() {
        zipkin.clear();
    }

    @Test
    void restClientKeepsBothServicesInOneTrace() throws Exception {
        call("/orders/book-1");

        List<Span> spans = awaitSpans(3);
        Span orderServer = find(spans, "order-service", "SERVER");
        Span orderClient = find(spans, "order-service", "CLIENT");
        Span stockServer = find(spans, "stock-service", "SERVER");

        assertThat(spans).extracting(Span::traceId).containsOnly(orderServer.traceId());
        assertThat(orderClient.parentId()).isEqualTo(orderServer.id());
        assertThat(stockServer.parentId()).isEqualTo(orderClient.id());
    }

    @Test
    void restTemplateFromTheBuilderKeepsTheTrace() throws Exception {
        call("/template/book-1");

        assertThat(awaitSpans(3)).extracting(Span::traceId).hasSize(3).containsOnly(
                find(zipkin.spans(), "order-service", "SERVER").traceId());
    }

    @Test
    void newRestTemplateCutsTheTraceInTwo() throws Exception {
        call("/broken/book-1");

        List<Span> spans = awaitSpans(2);
        assertThat(find(spans, "stock-service", "SERVER").traceId())
                .isNotEqualTo(find(spans, "order-service", "SERVER").traceId());
        assertThat(find(spans, "stock-service", "SERVER").parentId()).isEmpty();
    }

    @Test
    void asyncMethodLogsTheSameTraceId(CapturedOutput output) throws Exception {
        call("/orders/async-book");

        String traceId = find(awaitSpans(3), "order-service", "SERVER").traceId();
        await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                assertThat(output.getOut().lines())
                        .filteredOn(line -> line.contains("Sending receipt for async-book"))
                        .singleElement().asString().contains(traceId));
    }

    @Test
    void joinsATraceStartedByAnOldSleuthService() throws Exception {
        String sleuthTraceId = "4e5b9c0f9c2e7f1f";
        call("/orders/book-1", "X-B3-TraceId", sleuthTraceId,
                "X-B3-SpanId", "8c1e7d2b3f6a1e4d", "X-B3-Sampled", "1");

        assertThat(awaitSpans(3)).extracting(Span::traceId)
                .allSatisfy(id -> assertThat(id).endsWith(sleuthTraceId));
    }

    private static ConfigurableApplicationContext start(Class<?> app, String profile, String... args) {
        return new SpringApplicationBuilder(app).profiles(profile)
                .run(concat(args, "--server.port=0",
                        "--management.tracing.export.zipkin.endpoint=" + zipkin.endpoint()));
    }

    private static String[] concat(String[] first, String... second) {
        List<String> all = new ArrayList<>(List.of(first));
        all.addAll(List.of(second));
        return all.toArray(String[]::new);
    }

    private static String port(ConfigurableApplicationContext app) {
        return app.getEnvironment().getProperty("local.server.port");
    }

    private static void call(String path, String... headers) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(
                URI.create("http://localhost:" + port(orders) + path));
        if (headers.length > 0) {
            request.headers(headers);
        }
        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request.build(), HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(200);
    }

    private static List<Span> awaitSpans(int count) {
        await().atMost(Duration.ofSeconds(10)).until(() -> zipkin.spans().size() >= count);
        return zipkin.spans();
    }

    private static Span find(List<Span> spans, String service, String kind) {
        return spans.stream()
                .filter(span -> span.service().equals(service) && span.kind().equals(kind))
                .findFirst().orElseThrow();
    }
}
