package com.example.orders;

import java.math.BigDecimal;
import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.assertj.core.api.Assertions.assertThat;

/** Nothing listens on port 1, so this is what the service does when Kafka is down. */
@SpringBootTest(properties = {
        "spring.kafka.bootstrap-servers=localhost:1",
        "spring.kafka.admin.auto-create=false"
})
@AutoConfigureWebTestClient(timeout = "20s")
class KafkaDownTest {

    @Autowired
    WebTestClient client;

    @Autowired
    KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;

    @Test
    void callerGets503InsteadOfAFakeSuccess() {
        client.post().uri("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"customerEmail": "ann@example.com", "totalAmount": 49.90}
                        """)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    void sendBlocksTheCallingThreadWhenKafkaIsDown() {
        var event = new OrderCreatedEvent("o-1", "ann@example.com", BigDecimal.TEN);
        long start = System.nanoTime();
        try {
            kafkaTemplate.send("orders", event.orderId(), event); // the result is never awaited
        } catch (RuntimeException expected) {
            // depending on the failure, send() throws or returns a failed future
        }
        Duration blocked = Duration.ofNanos(System.nanoTime() - start);

        assertThat(blocked).isGreaterThan(Duration.ofMillis(1900)); // max.block.ms is 2000
    }
}
