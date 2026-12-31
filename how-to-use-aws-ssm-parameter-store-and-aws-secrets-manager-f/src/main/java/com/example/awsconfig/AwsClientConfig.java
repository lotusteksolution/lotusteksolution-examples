package com.example.awsconfig;

import java.time.Duration;

import com.github.benmanes.caffeine.cache.Ticker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.ssm.SsmClient;

@Configuration
public class AwsClientConfig {

    private static final Duration CALL_TIMEOUT = Duration.ofSeconds(5);

    @Bean
    SsmClient ssmClient(@Value("${app.aws-region}") String region) {
        return SsmClient.builder()
                .region(Region.of(region))
                .overrideConfiguration(c -> c.apiCallTimeout(CALL_TIMEOUT))
                .build();
    }

    @Bean
    SecretsManagerClient secretsManagerClient(@Value("${app.aws-region}") String region) {
        return SecretsManagerClient.builder()
                .region(Region.of(region))
                .overrideConfiguration(c -> c.apiCallTimeout(CALL_TIMEOUT))
                .build();
    }

    // The caches read time from here, so tests can move the clock
    @Bean
    Ticker cacheTicker() {
        return Ticker.systemTicker();
    }
}
