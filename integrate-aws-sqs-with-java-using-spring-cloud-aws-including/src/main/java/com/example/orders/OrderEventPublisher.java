package com.example.orders;

import io.awspring.cloud.sqs.operations.SendResult;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class OrderEventPublisher {

    private final SqsTemplate sqs;
    private final String queue;

    public OrderEventPublisher(SqsTemplate sqs, @Value("${app.orders.queue}") String queue) {
        this.sqs = sqs;
        this.queue = queue;
    }

    public SendResult<OrderEvent> publish(OrderEvent event) {
        return sqs.send(to -> to
                .queue(queue)
                .payload(event)
                .messageGroupId(event.orderId())
                .messageDeduplicationId(event.orderId() + "-" + event.sequence()));
    }
}
