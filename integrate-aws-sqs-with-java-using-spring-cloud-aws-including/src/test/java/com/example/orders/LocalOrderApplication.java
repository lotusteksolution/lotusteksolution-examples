package com.example.orders;

import org.springframework.boot.SpringApplication;

/** Runs the real app against an in-memory SQS: mvn spring-boot:test-run */
public class LocalOrderApplication {

    public static void main(String[] args) {
        System.setProperty("spring.cloud.aws.sqs.endpoint", LocalSqs.start(3));
        System.setProperty("spring.cloud.aws.credentials.access-key", "x");
        System.setProperty("spring.cloud.aws.credentials.secret-key", "x");
        System.setProperty("app.orders.visibility-seconds", "5");
        SpringApplication.from(OrderApplication::main).run(args);
    }
}
