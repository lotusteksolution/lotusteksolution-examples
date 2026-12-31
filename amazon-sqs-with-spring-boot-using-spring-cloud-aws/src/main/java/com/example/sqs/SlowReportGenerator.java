package com.example.sqs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Stands in for your real slow work: a PDF, a video, a call to a slow API. */
@Component
public class SlowReportGenerator implements ReportGenerator {

    private static final Logger log = LoggerFactory.getLogger(SlowReportGenerator.class);

    @Override
    public void generate(ReportJob job) throws InterruptedException {
        log.info("Started report {}", job.reportId());
        Thread.sleep(45_000);
        log.info("Finished report {}", job.reportId());
    }
}
