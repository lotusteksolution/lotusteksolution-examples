package com.example.sqs;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import io.awspring.cloud.sqs.annotation.SqsListener;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest(properties = {
        "app.heartbeat.visibility-seconds=2",
        "app.heartbeat.every=500ms"
})
@AutoConfigureMockMvc
@Import({SlowJobTest.CountingGenerator.class, SlowJobTest.NaiveListener.class})
class SlowJobTest {

    static final Duration JOB_TIME = Duration.ofSeconds(5);

    @DynamicPropertySource
    static void sqs(DynamicPropertyRegistry registry) {
        LocalSqs.createQueue("reports", 2);
        LocalSqs.createQueue("reports-naive", 2);
        registry.add("spring.cloud.aws.endpoint", () -> LocalSqs.ENDPOINT);
        registry.add("spring.cloud.aws.credentials.access-key", () -> "test");
        registry.add("spring.cloud.aws.credentials.secret-key", () -> "test");
    }

    @Autowired SqsTemplate sqsTemplate;
    @Autowired CountingGenerator generator;
    @Autowired FinishedReports finished;
    @Autowired MockMvcTester mvc;

    @Test
    void naiveListenerRunsOneSlowJobMoreThanOnce() {
        ReportJob job = newJob("slow");

        sqsTemplate.send("reports-naive", job);

        await().atMost(Duration.ofSeconds(15))
                .untilAsserted(() -> assertThat(generator.runs(job)).isGreaterThan(1));
    }

    @Test
    void heartbeatListenerRunsOneSlowJobOnce() {
        ReportJob job = newJob("slow");

        sqsTemplate.send("reports", job);

        await().atMost(Duration.ofSeconds(15))
                .until(() -> finished.contains(job.reportId()) && LocalSqs.messagesIn("reports") == 0);
        assertThat(generator.runs(job)).isEqualTo(1);
    }

    @Test
    void lateDuplicateIsSkipped() {
        ReportJob job = newJob("fast");
        sqsTemplate.send("reports", job);
        await().atMost(Duration.ofSeconds(15)).until(() -> finished.contains(job.reportId()));

        sqsTemplate.send("reports", job);

        await().atMost(Duration.ofSeconds(15)).until(() -> LocalSqs.messagesIn("reports") == 0);
        assertThat(generator.runs(job)).isEqualTo(1);
    }

    @Test
    void failedJobIsRetried() {
        ReportJob job = newJob("fails-once");

        sqsTemplate.send("reports", job);

        await().atMost(Duration.ofSeconds(15)).until(() -> finished.contains(job.reportId()));
        assertThat(generator.runs(job)).isEqualTo(2);
    }

    @Test
    void endpointAnswersBeforeTheReportIsDone() {
        assertThat(mvc.post().uri("/reports").param("customer", "fast"))
                .hasStatus(HttpStatus.ACCEPTED)
                .bodyJson().extractingPath("$.reportId").isNotNull();
    }

    private static ReportJob newJob(String customer) {
        return new ReportJob(UUID.randomUUID().toString(), customer);
    }

    /** The listener most tutorials stop at. */
    static class NaiveListener {

        private final ReportGenerator generator;

        NaiveListener(ReportGenerator generator) {
            this.generator = generator;
        }

        @SqsListener("reports-naive")
        void handle(ReportJob job) throws Exception {
            generator.generate(job);
        }
    }

    @Primary
    static class CountingGenerator implements ReportGenerator {

        private final Map<String, Integer> runs = new ConcurrentHashMap<>();

        @Override
        public void generate(ReportJob job) throws InterruptedException {
            int run = runs.merge(job.reportId(), 1, Integer::sum);
            if (job.customer().equals("slow")) {
                Thread.sleep(JOB_TIME.toMillis());
            }
            if (job.customer().equals("fails-once") && run == 1) {
                throw new IllegalStateException("First try fails on purpose");
            }
        }

        int runs(ReportJob job) {
            return runs.getOrDefault(job.reportId(), 0);
        }
    }
}
