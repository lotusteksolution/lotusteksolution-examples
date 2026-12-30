package com.example.sesmail;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.retries.DefaultRetryStrategy;
import software.amazon.awssdk.retries.api.RetryStrategy;
import software.amazon.awssdk.services.sesv2.SesV2Client;
import software.amazon.awssdk.services.sesv2.SesV2ClientBuilder;
import software.amazon.awssdk.services.sesv2.model.TooManyRequestsException;

@Configuration
public class SesConfig {

    @Bean
    public SesV2Client sesV2Client(SesProperties properties) {
        // Retry only when SES clearly said "not accepted, slow down".
        // A timeout is different: SES may already have taken the email.
        RetryStrategy retryOnlyThrottling = DefaultRetryStrategy.standardStrategyBuilder()
                .useClientDefaults(false)
                .retryOnException(TooManyRequestsException.class)
                .build();

        // No credentialsProvider: the SDK finds credentials with its default chain
        SesV2ClientBuilder builder = SesV2Client.builder()
                .region(Region.of(properties.region()))
                .overrideConfiguration(config -> config
                        .apiCallAttemptTimeout(properties.attemptTimeout())
                        .retryStrategy(retryOnlyThrottling));

        if (properties.endpoint() != null) {
            builder.endpointOverride(properties.endpoint());
        }
        return builder.build();
    }
}
