package com.example.sqs;

import org.springframework.boot.SpringApplication;

/** Runs the real app against the in-memory SQS: mvn spring-boot:test-run */
class TestSqsApplication {

    public static void main(String[] args) {
        LocalSqs.createQueue("reports", 30);
        System.setProperty("spring.cloud.aws.endpoint", LocalSqs.ENDPOINT);
        System.setProperty("spring.cloud.aws.credentials.access-key", "test");
        System.setProperty("spring.cloud.aws.credentials.secret-key", "test");
        SpringApplication.run(SqsApplication.class, args);
    }
}
