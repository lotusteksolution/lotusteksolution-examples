package com.example.types;

import org.springframework.stereotype.Component;

@Component
public class ConstructorGreeter {

    private final GreetingService greetings;

    public ConstructorGreeter(GreetingService greetings) {
        this.greetings = greetings;
    }

    public String greet(String name) {
        return greetings.greet(name);
    }
}
