package com.example.orders;

import java.util.Map;

import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.QueueAttributeName;

/** Creates the FIFO queue and its dead-letter queue. Run it from a setup job, not on every start. */
public final class OrderQueues {

    private OrderQueues() {
    }

    public static void create(SqsAsyncClient sqs, String queue, String deadLetterQueue, int maxReceiveCount) {
        String dlqUrl = sqs.createQueue(r -> r.queueName(deadLetterQueue).attributes(Map.of(
                QueueAttributeName.FIFO_QUEUE, "true",
                QueueAttributeName.MESSAGE_RETENTION_PERIOD, "1209600"))).join().queueUrl();

        String dlqArn = sqs.getQueueAttributes(r -> r.queueUrl(dlqUrl)
                        .attributeNames(QueueAttributeName.QUEUE_ARN)).join()
                .attributes().get(QueueAttributeName.QUEUE_ARN);

        String redrivePolicy = """
                {"deadLetterTargetArn":"%s","maxReceiveCount":%d}""".formatted(dlqArn, maxReceiveCount);

        sqs.createQueue(r -> r.queueName(queue).attributes(Map.of(
                QueueAttributeName.FIFO_QUEUE, "true",
                QueueAttributeName.REDRIVE_POLICY, redrivePolicy))).join();
    }
}
