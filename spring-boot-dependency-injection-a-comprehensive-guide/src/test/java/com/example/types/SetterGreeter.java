package com.example.types;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SetterGreeter {

    private GreetingService greetings;

    @Autowired
    public void setGreetings(GreetingService greetings) {
        this.greetings = greetings;
    }

    public String greet(String name) {
        return greetings.greet(name);
    }
}
