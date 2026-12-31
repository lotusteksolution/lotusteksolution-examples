package com.example.sqs;

import java.net.URI;
import java.util.Map;

import org.elasticmq.rest.sqs.SQSRestServer;
import org.elasticmq.rest.sqs.SQSRestServerBuilder;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.QueueAttributeName;

/** An in-memory SQS server inside the JVM: no Docker, no AWS account. */
final class LocalSqs {

    private static final SQSRestServer SERVER = SQSRestServerBuilder.withDynamicPort().start();

    static final String ENDPOINT =
            "http://localhost:" + SERVER.waitUntilStarted().localAddress().getPort();

    static final SqsAsyncClient CLIENT = SqsAsyncClient.builder()
            .endpointOverride(URI.create(ENDPOINT))
            .region(Region.US_EAST_1)
            .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("test", "test")))
            .build();

    private LocalSqs() {
    }

    static void createQueue(String name, int visibilitySeconds) {
        CLIENT.createQueue(request -> request.queueName(name).attributes(
                Map.of(QueueAttributeName.VISIBILITY_TIMEOUT, String.valueOf(visibilitySeconds)))).join();
    }

    /** Messages waiting plus messages a consumer is working on. */
    static int messagesIn(String name) {
        String url = CLIENT.getQueueUrl(request -> request.queueName(name)).join().queueUrl();
        Map<QueueAttributeName, String> counts = CLIENT.getQueueAttributes(request -> request.queueUrl(url)
                .attributeNames(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES,
                        QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES_NOT_VISIBLE)).join().attributes();
        return counts.values().stream().mapToInt(Integer::parseInt).sum();
    }
}
