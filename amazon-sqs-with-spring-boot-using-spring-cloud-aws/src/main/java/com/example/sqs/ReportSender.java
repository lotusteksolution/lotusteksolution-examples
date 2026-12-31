package com.example.sqs;

import io.awspring.cloud.sqs.operations.SqsTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ReportSender {

    private final SqsTemplate sqsTemplate;
    private final String queue;

    public ReportSender(SqsTemplate sqsTemplate, @Value("${app.report-queue}") String queue) {
        this.sqsTemplate = sqsTemplate;
        this.queue = queue;
    }

    public void send(ReportJob job) {
        sqsTemplate.send(queue, job);
    }
}
