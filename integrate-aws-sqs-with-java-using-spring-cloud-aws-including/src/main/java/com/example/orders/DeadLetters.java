package com.example.orders;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.MessageSystemAttributeName;
import software.amazon.awssdk.services.sqs.model.QueueAttributeName;

@Service
public class DeadLetters {

    private final SqsAsyncClient sqs;
    private final String queue;
    private final String deadLetterQueue;

    public DeadLetters(SqsAsyncClient sqs,
            @Value("${app.orders.queue}") String queue,
            @Value("${app.orders.dead-letter-queue}") String deadLetterQueue) {
        this.sqs = sqs;
        this.queue = queue;
        this.deadLetterQueue = deadLetterQueue;
    }

    public int count() {
        String url = url(deadLetterQueue);
        return Integer.parseInt(sqs.getQueueAttributes(r -> r.queueUrl(url)
                        .attributeNames(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES)).join()
                .attributes().get(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES));
    }

    /** Moves the waiting dead letters back to the main queue, oldest first. */
    public int redrive() {
        String from = url(deadLetterQueue);
        String to = url(queue);
        int waiting = count(); // fixed up front, so a message that fails again cannot loop forever
        int moved = 0;

        while (moved < waiting) {
            List<Message> batch = sqs.receiveMessage(r -> r.queueUrl(from)
                    .maxNumberOfMessages(10)
                    .waitTimeSeconds(1)
                    .messageAttributeNames("All")
                    .messageSystemAttributeNames(MessageSystemAttributeName.MESSAGE_GROUP_ID)).join().messages();
            if (batch.isEmpty()) {
                break;
            }
            for (Message message : batch) {
                sqs.sendMessage(r -> r.queueUrl(to)
                        .messageBody(message.body())
                        .messageAttributes(message.messageAttributes())
                        .messageGroupId(message.attributes().get(MessageSystemAttributeName.MESSAGE_GROUP_ID))
                        .messageDeduplicationId("redrive-" + message.messageId())).join();
                sqs.deleteMessage(r -> r.queueUrl(from).receiptHandle(message.receiptHandle())).join();
                moved++;
            }
        }
        return moved;
    }

    private String url(String name) {
        return sqs.getQueueUrl(r -> r.queueName(name)).join().queueUrl();
    }
}
