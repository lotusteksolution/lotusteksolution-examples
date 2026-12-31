package com.example;

import java.util.ArrayList;
import java.util.List;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSBatchResponse;
import com.amazonaws.services.lambda.runtime.events.SQSBatchResponse.BatchItemFailure;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

public class SqsEventHandler implements RequestHandler<SQSEvent, SQSBatchResponse> {

    private final ObjectMapper json = new ObjectMapper();
    private final OrderStore orders;

    /** Lambda calls this one, once per cold start. */
    public SqsEventHandler() {
        this(new DynamoDbOrderStore(
                DynamoDbClient.builder().httpClient(UrlConnectionHttpClient.create()).build(),
                System.getenv("ORDERS_TABLE")));
    }

    /** Tests call this one. */
    SqsEventHandler(OrderStore orders) {
        this.orders = orders;
    }

    @Override
    public SQSBatchResponse handleRequest(SQSEvent event, Context context) {
        List<BatchItemFailure> failures = new ArrayList<>();

        for (SQSEvent.SQSMessage message : event.getRecords()) {
            try {
                process(message, context);
            } catch (Exception e) {
                context.getLogger().log("FAILED " + message.getMessageId() + ": " + e.getMessage() + "\n");
                failures.add(new BatchItemFailure(message.getMessageId()));
            }
        }
        return new SQSBatchResponse(failures);
    }

    private void process(SQSEvent.SQSMessage message, Context context) throws JsonProcessingException {
        OrderPlaced order = json.readValue(message.getBody(), OrderPlaced.class);
        boolean isNew = orders.saveIfNew(order);
        context.getLogger().log((isNew ? "SAVED " : "DUPLICATE ") + order.orderId() + "\n");
    }
}
