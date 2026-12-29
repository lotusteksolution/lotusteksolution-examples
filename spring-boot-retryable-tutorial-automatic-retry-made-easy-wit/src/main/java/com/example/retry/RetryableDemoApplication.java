package com.example.retry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.resilience.annotation.EnableResilientMethods;

@SpringBootApplication
@EnableResilientMethods
public class RetryableDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(RetryableDemoApplication.class, args);
    }
}
