package com.example.wallet;

/** Sends one event to the outside world, for example to an SQS queue. */
public interface MessageSender {

    void send(long eventId, String payload);
}
