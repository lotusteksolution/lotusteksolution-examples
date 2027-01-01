package com.example.types;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class FieldGreeter {

    @Autowired
    private GreetingService greetings;

    public String greet(String name) {
        return greetings.greet(name);
    }
}
