package com.example.orders;

import java.time.Duration;
import java.util.UUID;

import io.awspring.cloud.sqs.listener.SqsHeaders.MessageSystemAttributes;
import io.awspring.cloud.sqs.operations.SendResult;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static com.example.orders.OrderEvent.Type.CREATED;
import static com.example.orders.OrderEvent.Type.PAID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.awaitility.Awaitility.await;

class FifoSendTest extends SqsTestBase {

    @Autowired
    SqsTemplate sqs;

    @Test
    void usesTheOrderIdAsTheGroup() {
        SendResult<OrderEvent> result = publisher.publish(new OrderEvent(orderId, 1, CREATED));

        assertThat(groupOf(result)).isEqualTo(orderId);
    }

    @Test
    void theOldHeaderIsIgnoredAndEveryMessageGetsARandomGroup() {
        SendResult<OrderEvent> result = sqs.send(to -> to
                .queue("orders.fifo")
                .payload(new OrderEvent(orderId, 1, CREATED))
                .header("message-group-id", orderId));

        assertThat(groupOf(result)).isNotEqualTo(orderId);
        assertThatCode(() -> UUID.fromString(groupOf(result))).doesNotThrowAnyException();
    }

    @Test
    void sendingTheSameEventAgainIsSilentlyDropped() {
        payments.setDown(true);
        publish(1, CREATED);
        publish(2, PAID);
        awaitDeadLetters(1);
        payments.setDown(false);

        publish(2, PAID); // accepted by SQS, never delivered

        await().during(Duration.ofSeconds(4)).atMost(Duration.ofSeconds(6))
                .until(() -> steps.done(orderId).size() == 1);
    }

    private static String groupOf(SendResult<?> result) {
        return (String) result.message().getHeaders()
                .get(MessageSystemAttributes.SQS_MESSAGE_GROUP_ID_HEADER);
    }
}
