package com.example.configdemo.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Writes the email to the log. Nothing leaves the machine. */
public class LogEmailSender implements EmailSender {

    private static final Logger log = LoggerFactory.getLogger(LogEmailSender.class);

    private final EmailProperties properties;

    public LogEmailSender(EmailProperties properties) {
        this.properties = properties;
    }

    @Override
    public void send(String to, String subject, String body) {
        log.info("NOT SENT: from={} to={} subject={}{}",
                properties.from(), to, properties.subjectPrefix(), subject);
    }
}
