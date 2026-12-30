package com.example.orders;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.amazonaws.services.lambda.runtime.events.SQSBatchResponse;
import com.amazonaws.services.lambda.runtime.events.SQSBatchResponse.BatchItemFailure;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class OrderFunctions {

    private static final Logger log = LoggerFactory.getLogger(OrderFunctions.class);

    @Bean
    Function<SQSEvent, SQSBatchResponse> processOrders(JsonMapper json, OrderStore store) {
        return event -> {
            List<BatchItemFailure> failures = new ArrayList<>();
            for (SQSEvent.SQSMessage message : event.getRecords()) {
                try {
                    Order order = json.readValue(message.getBody(), Order.class);
                    boolean saved = store.saveIfNew(order);
                    log.info("order {} {}", order.orderId(), saved ? "saved" : "skipped, already saved");
                } catch (Exception e) {
                    log.error("message {} failed, SQS will retry it", message.getMessageId(), e);
                    failures.add(new BatchItemFailure(message.getMessageId()));
                }
            }
            return new SQSBatchResponse(failures);
        };
    }
}
