package com.example.orders;

import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.awaitility.Awaitility.await;

@SpringBootTest(properties = {
        "app.orders.visibility-seconds=1",
        "spring.cloud.aws.sqs.listener.poll-timeout=1s",
        "logging.level.io.awspring.cloud.sqs.listener.sink=off",
        "spring.cloud.aws.credentials.access-key=x",
        "spring.cloud.aws.credentials.secret-key=x",
        "spring.datasource.url=jdbc:h2:mem:${random.uuid};DB_CLOSE_DELAY=-1"
})
@DirtiesContext
abstract class SqsTestBase {

    @Autowired
    OrderEventPublisher publisher;

    @Autowired
    OrderSteps steps;

    @Autowired
    DeadLetters deadLetters;

    @Autowired
    PaymentGateway payments;

    String orderId;

    @DynamicPropertySource
    static void sqs(DynamicPropertyRegistry registry) {
        String endpoint = LocalSqs.start(3);
        registry.add("spring.cloud.aws.sqs.endpoint", () -> endpoint);
    }

    @BeforeEach
    void newOrder() {
        payments.setDown(false);
        orderId = "order-" + UUID.randomUUID();
    }

    void publish(int sequence, OrderEvent.Type type) {
        publisher.publish(new OrderEvent(orderId, sequence, type));
    }

    void awaitDeadLetters(int expected) {
        await().atMost(Duration.ofSeconds(30)).until(() -> deadLetters.count() == expected);
    }
}
