package com.example.traps.duplicate;

import org.springframework.stereotype.Component;

@Component
public class Mailer {

    private final String host;

    public Mailer() {
        this("localhost");
    }

    public Mailer(String host) {
        this.host = host;
    }

    public String host() {
        return host;
    }
}
