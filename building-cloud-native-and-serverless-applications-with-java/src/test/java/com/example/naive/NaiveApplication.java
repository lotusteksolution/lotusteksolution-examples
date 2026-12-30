package com.example.naive;

import java.util.function.Function;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/** The String-in, String-out function many tutorials connect to SQS. */
@SpringBootApplication
public class NaiveApplication {

    @Bean
    Function<String, String> processMessage() {
        return message -> message.toUpperCase();
    }
}
