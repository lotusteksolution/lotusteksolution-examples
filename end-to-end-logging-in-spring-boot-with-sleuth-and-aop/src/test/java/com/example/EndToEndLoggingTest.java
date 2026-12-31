package com.example;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

// Sampling is 0 on purpose: the IDs must be in the logs even when no span is exported
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = "management.tracing.sampling.probability=0.0")
@ExtendWith(OutputCaptureExtension.class)
class EndToEndLoggingTest {

    private static final String INCOMING_TRACE = "4bf92f3577b34da6a3ce929d0e0e4736";
    private static final Pattern IDS = Pattern.compile("\\[user-service,([0-9a-f]{32}),([0-9a-f]{16})]");

    @LocalServerPort
    int port;

    RestTestClient client;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    @Test
    void everyLineOfOneRequestSharesTheTraceIdEvenInAsyncCode(CapturedOutput output) {
        post("""
                {"name":"Alice","email":"alice@example.com","password":"s3cret-pass"}""")
                .expectStatus().isCreated();
        await().atMost(Duration.ofSeconds(5))
                .until(() -> output.getOut().contains("<-- WelcomeMailer.sendWelcome"));

        List<String> lines = linesWith(output, "UserController.", "UserService.", "WelcomeMailer.", "Welcome mail");

        assertThat(lines).hasSize(7);
        assertThat(lines).allSatisfy(line -> assertThat(traceId(line)).isEqualTo(INCOMING_TRACE));
        // controller, service and mailer each have their own span
        assertThat(lines.stream().map(EndToEndLoggingTest::spanId).distinct()).hasSize(3);
    }

    @Test
    void passwordNeverReachesTheLogs(CapturedOutput output) {
        post("""
                {"name":"Alice","email":"alice@example.com","password":"s3cret-pass"}""")
                .expectStatus().isCreated();

        assertThat(output.getOut()).contains("\"password\":\"***\"").doesNotContain("s3cret-pass");
    }

    @Test
    void unexpectedErrorGivesOneStackTraceAndTheTraceIdToTheCaller(CapturedOutput output) {
        post("""
                {"email":"bob@example.com","password":"s3cret-pass"}""")
                .expectStatus().isEqualTo(500)
                .expectBody().jsonPath("$.traceId").isEqualTo(INCOMING_TRACE);

        assertThat(linesWith(output, "threw NullPointerException")).hasSize(2);
        assertThat(linesWith(output, "java.lang.NullPointerException")).hasSize(1);
        assertThat(traceId(linesWith(output, "Request failed").get(0))).isEqualTo(INCOMING_TRACE);
    }

    @Test
    void badInputIsA400WithoutAStackTrace(CapturedOutput output) {
        post("""
                {"name":"Bob","email":"bob@example.com","password":"short"}""")
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.traceId").isEqualTo(INCOMING_TRACE);

        assertThat(output.getOut()).doesNotContain("java.lang.IllegalArgumentException");
    }

    private RestTestClient.ResponseSpec post(String json) {
        return client.post().uri("/users")
                .header("traceparent", "00-" + INCOMING_TRACE + "-00f067aa0ba902b7-00")
                .contentType(MediaType.APPLICATION_JSON)
                .body(json)
                .exchange();
    }

    static List<String> linesWith(CapturedOutput output, String... texts) {
        return output.getOut().lines().filter(line -> List.of(texts).stream().anyMatch(line::contains)).toList();
    }

    static String traceId(String line) {
        return ids(line).group(1);
    }

    static String spanId(String line) {
        return ids(line).group(2);
    }

    private static Matcher ids(String line) {
        Matcher matcher = IDS.matcher(line);
        assertThat(matcher.find()).as("IDs in: " + line).isTrue();
        return matcher;
    }
}
