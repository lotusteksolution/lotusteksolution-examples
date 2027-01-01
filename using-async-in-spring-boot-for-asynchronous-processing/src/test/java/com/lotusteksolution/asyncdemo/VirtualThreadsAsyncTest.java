package com.lotusteksolution.asyncdemo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootTest(
        classes = VirtualThreadsAsyncTest.VirtualAsyncConfig.class,
        properties = "spring.threads.virtual.enabled=true")
class VirtualThreadsAsyncTest {

    @Autowired
    private VirtualWorker worker;

    @Test
    void asyncRunsOnVirtualThreadWhenEnabled() {
        Boolean isVirtual = worker.isRunningOnVirtualThread().join();
        assertThat(isVirtual).isTrue();
    }

    @Configuration
    @EnableAutoConfiguration
    @EnableAsync
    static class VirtualAsyncConfig {

        @Bean
        VirtualWorker virtualWorker() {
            return new VirtualWorker();
        }
    }

    static class VirtualWorker {

        @Async
        public CompletableFuture<Boolean> isRunningOnVirtualThread() {
            return CompletableFuture.completedFuture(Thread.currentThread().isVirtual());
        }
    }
}
