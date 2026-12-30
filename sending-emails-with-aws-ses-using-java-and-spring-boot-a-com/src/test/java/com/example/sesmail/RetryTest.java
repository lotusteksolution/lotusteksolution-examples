package com.example.sesmail;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.retries.DefaultRetryStrategy;
import software.amazon.awssdk.retries.api.RetryStrategy;
import software.amazon.awssdk.services.sesv2.SesV2Client;
import software.amazon.awssdk.services.sesv2.model.TooManyRequestsException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RetryTest {

    static final Duration ATTEMPT_TIMEOUT = Duration.ofSeconds(1);
    static final Duration TOO_LATE = Duration.ofSeconds(3);
    static final EmailRequest EMAIL = new EmailRequest("reader@example.com", "Hello", "Sent with SES", null);

    final FakeSes ses = new FakeSes();
    final SesProperties properties =
            new SesProperties("us-east-1", "verified.sender@example.com", null, ses.endpoint(), ATTEMPT_TIMEOUT);

    @AfterEach
    void stop() {
        ses.close();
    }

    @Test
    void defaultClientSendsTheSameEmailAgainAfterATimeout() {
        ses.nextAcceptsButAnswersAfter(TOO_LATE);

        try (SesV2Client defaultClient = SesV2Client.builder()
                .region(Region.US_EAST_1)
                .endpointOverride(ses.endpoint())
                .overrideConfiguration(config -> config.apiCallAttemptTimeout(ATTEMPT_TIMEOUT))
                .build()) {
            new EmailService(defaultClient, properties).send(EMAIL);
        }

        // One send() call, but SES received the email twice
        assertThat(ses.requests()).hasSize(2);
    }

    @Test
    void customStrategyStillResendsIfClientDefaultsStayOn() {
        ses.nextAcceptsButAnswersAfter(TOO_LATE);
        RetryStrategy withoutTheFlag = DefaultRetryStrategy.standardStrategyBuilder()
                .retryOnException(TooManyRequestsException.class)
                .build();

        try (SesV2Client client = SesV2Client.builder()
                .region(Region.US_EAST_1)
                .endpointOverride(ses.endpoint())
                .overrideConfiguration(config -> config
                        .apiCallAttemptTimeout(ATTEMPT_TIMEOUT)
                        .retryStrategy(withoutTheFlag))
                .build()) {
            new EmailService(client, properties).send(EMAIL);
        }

        assertThat(ses.requests()).hasSize(2);
    }

    @Test
    void ourClientDoesNotResendAfterATimeout() {
        ses.nextAcceptsButAnswersAfter(TOO_LATE);

        try (SesV2Client client = new SesConfig().sesV2Client(properties)) {
            EmailService service = new EmailService(client, properties);
            assertThatThrownBy(() -> service.send(EMAIL)).isInstanceOf(SdkClientException.class);
        }

        assertThat(ses.requests()).hasSize(1);
    }

    @Test
    void ourClientStillRetriesWhenSesSaysSlowDown() {
        ses.nextFailsWith(429, "TooManyRequestsException", "Maximum sending rate exceeded.");

        try (SesV2Client client = new SesConfig().sesV2Client(properties)) {
            assertThat(new EmailService(client, properties).send(EMAIL)).isEqualTo("fake-message-id");
        }

        assertThat(ses.requests()).hasSize(2);
    }
}
