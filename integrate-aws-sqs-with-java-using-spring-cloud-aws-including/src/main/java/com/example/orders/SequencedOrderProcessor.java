package com.example.orders;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SequencedOrderProcessor implements OrderProcessor {

    private static final Logger log = LoggerFactory.getLogger(SequencedOrderProcessor.class);

    private final OrderSteps steps;
    private final PaymentGateway payments;

    public SequencedOrderProcessor(OrderSteps steps, PaymentGateway payments) {
        this.steps = steps;
        this.payments = payments;
    }

    @Override
    @Transactional
    public void process(OrderEvent event) {
        int last = steps.lastSequence(event.orderId());

        if (event.sequence() <= last) {
            log.info("{} #{} is already done, skipping", event.orderId(), event.sequence());
            return;
        }
        if (event.sequence() > last + 1) {
            throw new OrderGapException(event, last + 1);
        }

        steps.save(event);
        if (event.type() == OrderEvent.Type.PAID) {
            payments.capture(event.orderId());
        }
    }
}
