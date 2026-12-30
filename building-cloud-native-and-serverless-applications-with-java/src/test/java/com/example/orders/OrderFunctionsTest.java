package com.example.orders;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.function.Function;

import com.amazonaws.services.lambda.runtime.events.SQSBatchResponse;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class OrderFunctionsTest {

    private final InMemoryOrderStore store = new InMemoryOrderStore();
    private final Function<SQSEvent, SQSBatchResponse> function =
            new OrderFunctions().processOrders(JsonMapper.builder().build(), store);

    @Test
    void redeliveredOrderIsSavedOnce() {
        SQSEvent event = event(message("msg-1", """
                {"orderId":"A-1","sku":"tea-green","quantity":2}"""));

        function.apply(event);
        SQSBatchResponse second = function.apply(event);

        assertThat(store.count()).isEqualTo(1);
        assertThat(second.getBatchItemFailures()).isEmpty();
    }

    @Test
    void brokenJsonDoesNotStopTheMessagesAfterIt() {
        SQSBatchResponse response = function.apply(event(
                message("msg-1", "not json"),
                message("msg-2", """
                        {"orderId":"A-2","sku":"tea-black","quantity":1}""")));

        assertThat(response.getBatchItemFailures())
                .extracting(SQSBatchResponse.BatchItemFailure::getItemIdentifier)
                .containsExactly("msg-1");
        assertThat(store.count()).isEqualTo(1);
    }

    private static SQSEvent event(SQSEvent.SQSMessage... messages) {
        SQSEvent event = new SQSEvent();
        event.setRecords(List.of(messages));
        return event;
    }

    private static SQSEvent.SQSMessage message(String id, String body) {
        SQSEvent.SQSMessage message = new SQSEvent.SQSMessage();
        message.setMessageId(id);
        message.setBody(body);
        return message;
    }
}
