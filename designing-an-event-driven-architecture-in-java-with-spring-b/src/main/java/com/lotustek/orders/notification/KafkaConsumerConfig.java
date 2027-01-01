package com.lotustek.orders.notification;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.converter.RecordMessageConverter;
import org.springframework.kafka.support.converter.StringJacksonJsonMessageConverter;
import org.springframework.util.backoff.FixedBackOff;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class KafkaConsumerConfig {
    @Bean
    RecordMessageConverter jsonConverter(JsonMapper mapper) {
        return new StringJacksonJsonMessageConverter(mapper);
    }

    // 1 try + 3 retries, then the event moves to order-events-dlt
    @Bean
    DefaultErrorHandler errorHandler(KafkaTemplate<String, String> kafka) {
        return new DefaultErrorHandler(
                new DeadLetterPublishingRecoverer(kafka),
                new FixedBackOff(1000L, 3L));
    }
}
