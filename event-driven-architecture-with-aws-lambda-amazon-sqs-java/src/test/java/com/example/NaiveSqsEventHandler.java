package com.example;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/** The version most tutorials show. Kept in the tests to prove what goes wrong. */
public class NaiveSqsEventHandler implements RequestHandler<SQSEvent, Void> {

    private final ObjectMapper json = new ObjectMapper();
    private final OrderStore orders;

    NaiveSqsEventHandler(OrderStore orders) {
        this.orders = orders;
    }

    @Override
    public Void handleRequest(SQSEvent event, Context context) {
        for (SQSEvent.SQSMessage message : event.getRecords()) {
            try {
                orders.saveIfNew(json.readValue(message.getBody(), OrderPlaced.class));
            } catch (JsonProcessingException e) {
                throw new IllegalStateException(e);   // one bad message fails all of them
            }
        }
        return null;
    }
}
