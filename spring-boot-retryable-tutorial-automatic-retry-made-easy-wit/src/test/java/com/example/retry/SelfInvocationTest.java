package com.example.retry;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;

@SpringJUnitConfig(SelfInvocationTest.Config.class)
class SelfInvocationTest {

    @Configuration
    @EnableResilientMethods
    @Import(ReportJob.class)
    static class Config {
    }

    static class ReportJob {

        final AtomicInteger uploads = new AtomicInteger();

        public void run() {
            upload(); // same as this.upload(): skips the proxy, so no retry
        }

        @Retryable(maxRetries = 3, delay = 10)
        public void upload() {
            uploads.incrementAndGet();
            throw new IllegalStateException("storage is down");
        }

        public int uploads() {
            return uploads.get();
        }

        public void reset() {
            uploads.set(0);
        }
    }

    @Autowired
    ReportJob job;

    @Test
    void callingTheMethodFromTheSameClassSkipsTheRetry() {
        job.reset();
        assertThatThrownBy(job::run).isInstanceOf(IllegalStateException.class);
        assertThat(job.uploads()).isEqualTo(1);
    }

    @Test
    void callingItFromAnotherBeanRetries() {
        job.reset();
        assertThatThrownBy(job::upload).isInstanceOf(IllegalStateException.class);
        assertThat(job.uploads()).isEqualTo(4);
    }
}
