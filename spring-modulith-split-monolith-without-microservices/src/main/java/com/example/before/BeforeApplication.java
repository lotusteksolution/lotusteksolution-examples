package com.example.before;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** The tangled version of the shop, kept so the tests can show what is wrong with it. */
@SpringBootApplication
public class BeforeApplication {

    public static void main(String[] args) {
        SpringApplication.run(BeforeApplication.class, args);
    }
}
