package com.example.sqs;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MissingQueueTest {

    @Test
    void typoInTheQueueNameStopsStartup() {
        assertThatThrownBy(() -> SpringApplication.run(SqsApplication.class,
                "--server.port=0",
                "--spring.cloud.aws.endpoint=" + LocalSqs.ENDPOINT,
                "--spring.cloud.aws.credentials.access-key=test",
                "--spring.cloud.aws.credentials.secret-key=test",
                "--app.report-queue=reprots"))
                .hasStackTraceContaining("reprots");
    }
}
