package com.example.notifications;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
class KafkaConfig {

    @Bean
    NewTopic deadLetterTopic() {
        return TopicBuilder.name(DeadLetters.TOPIC).partitions(1).replicas(1).build();
    }
}
