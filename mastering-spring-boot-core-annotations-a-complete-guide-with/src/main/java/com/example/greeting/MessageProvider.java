package com.example.greeting;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class MessageProvider {

    private final String message;

    public MessageProvider(@Value("${app.greeting.message:Hello}") String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
