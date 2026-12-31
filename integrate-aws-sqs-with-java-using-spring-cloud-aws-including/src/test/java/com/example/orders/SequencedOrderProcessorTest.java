package com.example.orders;

import java.time.Duration;
import java.util.List;

import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static com.example.orders.OrderEvent.Type.CREATED;
import static com.example.orders.OrderEvent.Type.PAID;
import static com.example.orders.OrderEvent.Type.SHIPPED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

class SequencedOrderProcessorTest extends SqsTestBase {

    @Autowired
    SqsTemplate sqs;

    @Test
    void holdsTheShipmentUntilThePaymentIsRedriven() {
        payments.setDown(true);
        publish(1, CREATED);
        publish(2, PAID);
        awaitDeadLetters(1);

        publish(3, SHIPPED);
        awaitDeadLetters(2);
        assertThat(steps.done(orderId)).containsExactly("CREATED");

        payments.setDown(false);
        deadLetters.redrive();

        awaitSteps(orderId, "CREATED", "PAID", "SHIPPED");
        awaitDeadLetters(0);
    }

    @Test
    void oneStuckOrderDoesNotBlockTheOthers() {
        payments.setDown(true);
        publish(1, CREATED);
        publish(2, PAID);

        String other = orderId + "-other";
        publisher.publish(new OrderEvent(other, 1, CREATED));
        awaitSteps(other, "CREATED");
        assertThat(deadLetters.count()).isZero();

        payments.setDown(false);
        awaitSteps(orderId, "CREATED", "PAID");
    }

    @Test
    void skipsAnEventThatWasAlreadyProcessed() {
        publish(1, CREATED);
        awaitSteps(orderId, "CREATED");

        // Same event, new deduplication ID: SQS lets it through, the sequence check does not
        sqs.send(to -> to.queue("orders.fifo")
                .payload(new OrderEvent(orderId, 1, CREATED))
                .messageGroupId(orderId)
                .messageDeduplicationId(orderId + "-1-again"));
        publish(2, PAID);

        awaitSteps(orderId, "CREATED", "PAID");
        assertThat(deadLetters.count()).isZero();
    }

    private void awaitSteps(String order, String... expected) {
        await().atMost(Duration.ofSeconds(30))
                .untilAsserted(() -> assertThat(steps.done(order)).isEqualTo(List.of(expected)));
    }
}
