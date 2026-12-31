package com.example.notifications;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.common.TopicPartition;
import org.springframework.kafka.core.KafkaAdmin;

final class CommittedOffsets {

    private CommittedOffsets() {
    }

    /** The offset a consumer group would resume from after a crash. */
    static long of(KafkaAdmin admin, String group, String topic) throws Exception {
        try (var client = AdminClient.create(admin.getConfigurationProperties())) {
            var offset = client.listConsumerGroupOffsets(group).partitionsToOffsetAndMetadata().get()
                    .get(new TopicPartition(topic, 0));
            return offset == null ? 0 : offset.offset();
        }
    }
}
