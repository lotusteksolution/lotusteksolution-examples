package com.example.sqs;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import io.awspring.cloud.sqs.listener.Visibility;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class VisibilityHeartbeat {

    private static final Logger log = LoggerFactory.getLogger(VisibilityHeartbeat.class);

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final HeartbeatSettings settings;

    public VisibilityHeartbeat(HeartbeatSettings settings) {
        this.settings = settings;
    }

    /** Keeps the message hidden until the returned Beat is closed. */
    public Beat start(Visibility visibility) {
        long startedAt = System.nanoTime();
        long every = settings.every().toMillis();
        ScheduledFuture<?> task = scheduler.scheduleAtFixedRate(
                () -> extend(visibility, startedAt), every, every, TimeUnit.MILLISECONDS);
        return () -> task.cancel(false);
    }

    private void extend(Visibility visibility, long startedAt) {
        if (System.nanoTime() - startedAt > settings.maxJobTime().toNanos()) {
            log.warn("Job is over {}, no longer hiding its message", settings.maxJobTime());
            return;
        }
        visibility.changeToAsync(settings.visibilitySeconds()).exceptionally(error -> {
            log.warn("Could not extend the visibility timeout, will try again", error);
            return null;
        });
    }

    @PreDestroy
    void stop() {
        scheduler.shutdownNow();
    }

    public interface Beat extends AutoCloseable {
        @Override
        void close();
    }
}
