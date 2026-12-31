package com.example.sqs;

import io.awspring.cloud.sqs.annotation.SqsListener;
import io.awspring.cloud.sqs.listener.Visibility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ReportListener {

    private static final Logger log = LoggerFactory.getLogger(ReportListener.class);

    private final ReportGenerator generator;
    private final FinishedReports finished;
    private final VisibilityHeartbeat heartbeat;

    public ReportListener(ReportGenerator generator, FinishedReports finished, VisibilityHeartbeat heartbeat) {
        this.generator = generator;
        this.finished = finished;
        this.heartbeat = heartbeat;
    }

    @SqsListener(queueNames = "${app.report-queue}",
            messageVisibilitySeconds = "${app.heartbeat.visibility-seconds}")
    public void handle(ReportJob job, Visibility visibility) throws Exception {
        if (finished.contains(job.reportId())) {
            log.info("Report {} is already done, skipping the duplicate", job.reportId());
            return;
        }
        try (var beat = heartbeat.start(visibility)) {
            generator.generate(job);
            finished.add(job.reportId());
        }
    }
}
