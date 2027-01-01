package com.lotustek.orders;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class Topics {
    @Bean
    NewTopic orderEvents() {
        return TopicBuilder.name("order-events").partitions(6).replicas(1).build();
    }

    // Failed events keep their partition number, so use the same count
    @Bean
    NewTopic orderEventsDlt() {
        return TopicBuilder.name("order-events-dlt").partitions(6).replicas(1).build();
    }
}
