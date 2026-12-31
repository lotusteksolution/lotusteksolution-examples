package com.example.orders;

import java.time.Duration;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureWebTestClient
@EmbeddedKafka(topics = "orders", partitions = 3, bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class OrderPublishingTest {

    @Autowired
    WebTestClient client;

    @Autowired
    EmbeddedKafkaBroker broker;

    @Test
    void acceptedOrderIsAlreadyInKafka() {
        String orderId = client.post().uri("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"customerEmail": "ann@example.com", "totalAmount": 49.90}
                        """)
                .exchange()
                .expectStatus().isAccepted()
                .expectBody(OrderController.OrderAccepted.class)
                .returnResult().getResponseBody().orderId();

        var props = KafkaTestUtils.consumerProps(broker, "test", true);
        try (Consumer<String, String> consumer = new DefaultKafkaConsumerFactory<>(
                props, new StringDeserializer(), new StringDeserializer()).createConsumer()) {
            broker.consumeFromAnEmbeddedTopic(consumer, "orders");
            ConsumerRecord<String, String> record =
                    KafkaTestUtils.getSingleRecord(consumer, "orders", Duration.ofSeconds(10));

            assertThat(record.key()).isEqualTo(orderId);
            assertThat(record.value()).contains("ann@example.com", "49.9");
            assertThat(record.headers().lastHeader("__TypeId__")).isNull();
        }
    }

    @Test
    void invalidOrderIsRejectedBeforeKafka() {
        client.post().uri("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"customerEmail": "not-an-email", "totalAmount": -1}
                        """)
                .exchange()
                .expectStatus().isBadRequest();
    }
}
