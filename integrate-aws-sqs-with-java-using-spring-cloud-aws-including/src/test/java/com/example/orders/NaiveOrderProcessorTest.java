package com.example.orders;

import java.time.Duration;
import java.util.List;

import io.awspring.cloud.sqs.listener.SqsHeaders.MessageSystemAttributes;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

import static com.example.orders.OrderEvent.Type.CREATED;
import static com.example.orders.OrderEvent.Type.PAID;
import static com.example.orders.OrderEvent.Type.SHIPPED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/** Shows the bug: a textbook FIFO queue with a textbook dead-letter queue. */
class NaiveOrderProcessorTest extends SqsTestBase {

    @Autowired
    SqsTemplate sqs;

    @TestConfiguration
    static class NaiveConfig {

        @Bean
        @Primary
        OrderProcessor naiveProcessor(OrderSteps steps, PaymentGateway payments) {
            return event -> {
                if (event.type() == PAID) {
                    payments.capture(event.orderId());
                }
                steps.save(event);
            };
        }
    }

    @Test
    void shipsAnOrderNobodyPaidFor() {
        payments.setDown(true);
        int before = deadLetters.count();
        publish(1, CREATED);
        publish(2, PAID);
        awaitDeadLetters(before + 1);

        publish(3, SHIPPED);

        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertThat(steps.done(orderId)).containsExactly("CREATED", "SHIPPED"));
    }

    @Test
    void aMessageBatchedWithTheFailureDiesWithoutReachingTheListener() {
        payments.setDown(true);
        int before = deadLetters.count();

        sqs.sendMany("orders.fifo", List.of(message(1, CREATED), message(2, PAID), message(3, SHIPPED)));

        awaitDeadLetters(before + 2);
        assertThat(steps.done(orderId)).containsExactly("CREATED");
    }

    private Message<OrderEvent> message(int sequence, OrderEvent.Type type) {
        return MessageBuilder.withPayload(new OrderEvent(orderId, sequence, type))
                .setHeader(MessageSystemAttributes.SQS_MESSAGE_GROUP_ID_HEADER, orderId)
                .setHeader(MessageSystemAttributes.SQS_MESSAGE_DEDUPLICATION_ID_HEADER, orderId + "-" + sequence)
                .build();
    }
}
