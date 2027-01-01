package com.example.notify;

public class UnknownChannelException extends RuntimeException {

    public UnknownChannelException(String value) {
        super("Unknown channel: " + value);
    }
}
