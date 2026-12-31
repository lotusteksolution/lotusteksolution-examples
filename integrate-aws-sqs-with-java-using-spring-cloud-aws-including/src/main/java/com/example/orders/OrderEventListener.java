package com.example.orders;

import io.awspring.cloud.sqs.annotation.SqsListener;
import io.awspring.cloud.sqs.listener.SqsHeaders.MessageSystemAttributes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {

    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);

    private final OrderProcessor processor;

    public OrderEventListener(OrderProcessor processor) {
        this.processor = processor;
    }

    @SqsListener(queueNames = "${app.orders.queue}",
            messageVisibilitySeconds = "${app.orders.visibility-seconds}")
    public void onEvent(OrderEvent event,
            @Header(MessageSystemAttributes.SQS_APPROXIMATE_RECEIVE_COUNT) String receiveCount) {
        log.info("{} #{} {} (receive {})",
                event.orderId(), event.sequence(), event.type(), receiveCount);
        processor.process(event);
    }
}
