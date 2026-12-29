package com.example.greeting;

import java.time.Clock;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

@Service
public class GreetingService {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final MessageProvider messageProvider;
    private final Clock clock;

    public GreetingService(MessageProvider messageProvider, Clock clock) {
        this.messageProvider = messageProvider;
        this.clock = clock;
    }

    public String greet(String name) {
        return messageProvider.getMessage() + ", " + name + "! It is "
                + LocalTime.now(clock).format(TIME) + ".";
    }
}
