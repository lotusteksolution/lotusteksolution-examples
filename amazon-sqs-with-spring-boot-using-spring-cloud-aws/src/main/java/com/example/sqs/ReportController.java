package com.example.sqs;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reports")
public class ReportController {

    private final ReportSender sender;

    public ReportController(ReportSender sender) {
        this.sender = sender;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ReportJob request(@RequestParam String customer) {
        ReportJob job = new ReportJob(UUID.randomUUID().toString(), customer);
        sender.send(job);
        return job;
    }
}
