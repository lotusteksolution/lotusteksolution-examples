package com.example.users;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class WelcomeMailer {

    private static final Logger log = LoggerFactory.getLogger(WelcomeMailer.class);

    @Async
    public void sendWelcome(User user) {
        // a real app would call its mail provider here
        log.info("Welcome mail queued");
    }
}
