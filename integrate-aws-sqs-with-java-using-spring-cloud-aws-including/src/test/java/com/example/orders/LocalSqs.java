package com.example.orders;

import java.net.URI;

import org.elasticmq.rest.sqs.SQSRestServerBuilder;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;

/** Starts ElasticMQ inside the JVM and creates the queues on it. */
final class LocalSqs {

    private LocalSqs() {
    }

    static String start(int maxReceiveCount) {
        int port = SQSRestServerBuilder.withDynamicPort().start()
                .waitUntilStarted().localAddress().getPort();
        String endpoint = "http://localhost:" + port;

        try (SqsAsyncClient sqs = SqsAsyncClient.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.US_EAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("x", "x")))
                .build()) {
            OrderQueues.create(sqs, "orders.fifo", "orders-dlq.fifo", maxReceiveCount);
        }
        return endpoint;
    }
}
