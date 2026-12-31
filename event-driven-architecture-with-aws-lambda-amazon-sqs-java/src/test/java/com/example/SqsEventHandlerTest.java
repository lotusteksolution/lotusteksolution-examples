package com.example;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.amazonaws.services.lambda.runtime.events.SQSBatchResponse;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.serialization.factories.JacksonFactory;
import com.amazonaws.services.lambda.runtime.tests.EventLoader;

class SqsEventHandlerTest {

    private final InMemoryOrderStore store = new InMemoryOrderStore();
    private final SqsEventHandler handler = new SqsEventHandler(store);

    @Test
    void reportsOnlyTheBrokenMessageInTheJsonLambdaExpects() {
        SQSEvent event = EventLoader.loadSQSEvent("sqs-event.json");

        SQSBatchResponse response = handler.handleRequest(event, new TestContext());

        assertEquals(Set.of("order-1001"), store.savedIds);
        assertEquals("{\"batchItemFailures\":[{\"itemIdentifier\":\"2e1424d4-f796-459a-8184-9c92662be6da\"}]}",
                toLambdaJson(response));
    }

    @Test
    void sameOrderTwiceIsSavedOnceAndNotReportedAsAFailure() {
        FakeSqsTrigger trigger = new FakeSqsTrigger(5, true);
        String body = "{\"orderId\":\"order-1\",\"customer\":\"Ana\",\"amountCents\":1999}";
        trigger.send("message-1", body);
        trigger.send("message-2", body);   // same order, different SQS message id

        trigger.runUntilEmpty(handler);

        assertEquals(Set.of("order-1"), store.savedIds);
        assertEquals(0, trigger.deadLetterQueue.size());
    }

    @Test
    void lambdaCanCreateTheHandlerWithRealClients() {
        System.setProperty("aws.region", "us-east-1");   // Lambda sets AWS_REGION for you

        assertDoesNotThrow(() -> new SqsEventHandler());
    }

    private static String toLambdaJson(SQSBatchResponse response) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JacksonFactory.getInstance().getSerializer(SQSBatchResponse.class).toJson(response, out);
        return out.toString(StandardCharsets.UTF_8);
    }
}
