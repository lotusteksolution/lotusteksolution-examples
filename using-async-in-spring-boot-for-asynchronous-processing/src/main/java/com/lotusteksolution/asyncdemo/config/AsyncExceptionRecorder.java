package com.lotusteksolution.asyncdemo.config;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;

public class AsyncExceptionRecorder implements AsyncUncaughtExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(AsyncExceptionRecorder.class);

    public record RecordedError(String methodName, Throwable cause) {
    }

    private final BlockingQueue<RecordedError> errors = new LinkedBlockingQueue<>();

    @Override
    public void handleUncaughtException(Throwable ex, Method method, Object... params) {
        log.error("Uncaught async error in {}({})", method.getName(), Arrays.toString(params), ex);
        errors.offer(new RecordedError(method.getName(), ex));
    }

    public RecordedError awaitNext(Duration timeout) throws InterruptedException {
        return errors.poll(timeout.toMillis(), TimeUnit.MILLISECONDS);
    }

    public boolean isEmpty() {
        return errors.isEmpty();
    }

    public void clear() {
        errors.clear();
    }
}
