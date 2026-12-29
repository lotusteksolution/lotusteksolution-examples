package com.example.retry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.resilience.retry.MethodRetryEvent;
import org.springframework.stereotype.Component;

@Component
public class RetryLogger {

    private static final Logger log = LoggerFactory.getLogger(RetryLogger.class);

    @EventListener
    public void onFailure(MethodRetryEvent event) {
        log.warn("{} failed ({}), giving up: {}",
                event.getMethod().getName(),
                event.getFailure().getClass().getSimpleName(),
                event.isRetryAborted());
    }
}
