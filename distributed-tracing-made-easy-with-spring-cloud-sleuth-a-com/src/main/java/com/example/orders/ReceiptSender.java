package com.example.orders;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
class ReceiptSender {

    private static final Logger log = LoggerFactory.getLogger(ReceiptSender.class);

    @Async
    public void send(String sku) {
        log.info("Sending receipt for {}", sku);
    }
}
