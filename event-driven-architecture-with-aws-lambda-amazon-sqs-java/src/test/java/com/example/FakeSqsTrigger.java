package com.example;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSBatchResponse;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;

/**
 * An in-memory SQS queue plus Lambda trigger that follows the documented rules:
 * an exception fails the batch, a reported id goes back to the queue, everything else
 * is deleted, and a message received maxReceiveCount times moves to the dead-letter queue.
 */
class FakeSqsTrigger {

    private final int maxReceiveCount;
    private final boolean reportBatchItemFailures;

    final List<SQSMessage> queue = new ArrayList<>();
    final List<SQSMessage> deadLetterQueue = new ArrayList<>();
    private final Map<String, Integer> receiveCounts = new HashMap<>();

    FakeSqsTrigger(int maxReceiveCount, boolean reportBatchItemFailures) {
        this.maxReceiveCount = maxReceiveCount;
        this.reportBatchItemFailures = reportBatchItemFailures;
    }

    void send(String messageId, String body) {
        SQSMessage message = new SQSMessage();
        message.setMessageId(messageId);
        message.setBody(body);
        queue.add(message);
    }

    void runUntilEmpty(RequestHandler<SQSEvent, ?> handler) {
        while (!queue.isEmpty()) {
            List<SQSMessage> batch = new ArrayList<>(queue.subList(0, Math.min(10, queue.size())));
            queue.removeAll(batch);

            SQSEvent event = new SQSEvent();
            event.setRecords(batch);
            Set<String> failedIds = invoke(handler, event);

            for (SQSMessage message : batch) {
                int received = receiveCounts.merge(message.getMessageId(), 1, Integer::sum);
                if (failedIds.contains(message.getMessageId())) {
                    (received >= maxReceiveCount ? deadLetterQueue : queue).add(message);
                }
            }
        }
    }

    private Set<String> invoke(RequestHandler<SQSEvent, ?> handler, SQSEvent event) {
        Set<String> allIds = new HashSet<>();
        event.getRecords().forEach(message -> allIds.add(message.getMessageId()));

        Object result;
        try {
            result = handler.handleRequest(event, new TestContext());
        } catch (RuntimeException e) {
            return allIds;
        }
        if (!reportBatchItemFailures || !(result instanceof SQSBatchResponse response)) {
            return Set.of();
        }
        Set<String> failedIds = new HashSet<>();
        response.getBatchItemFailures().forEach(failure -> failedIds.add(failure.getItemIdentifier()));
        return allIds.containsAll(failedIds) ? failedIds : allIds;
    }
}
