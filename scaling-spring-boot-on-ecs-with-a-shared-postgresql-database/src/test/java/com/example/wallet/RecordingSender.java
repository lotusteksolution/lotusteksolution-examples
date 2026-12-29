package com.example.wallet;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/** Remembers what this container sent; a test can also make it slow. */
@Component
@Primary
public class RecordingSender implements MessageSender {

    final List<Long> sent = new CopyOnWriteArrayList<>();
    volatile Runnable beforeSend = () -> { };

    @Override
    public void send(long eventId, String payload) {
        beforeSend.run();
        sent.add(eventId);
    }
}
