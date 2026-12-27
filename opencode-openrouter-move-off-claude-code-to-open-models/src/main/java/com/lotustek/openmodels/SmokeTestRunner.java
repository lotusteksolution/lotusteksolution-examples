package com.lotustek.openmodels;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Run with --openmodel.smoke-test=true to send one real request before you start OpenCode. */
@Component
@ConditionalOnProperty(name = "openmodel.smoke-test", havingValue = "true")
public class SmokeTestRunner implements CommandLineRunner {

    private final OpenModelClient client;

    public SmokeTestRunner(OpenModelClient client) {
        this.client = client;
    }

    @Override
    public void run(String... args) {
        System.out.println("Model says: " + client.ask("Reply with the single word: pong"));
    }
}
