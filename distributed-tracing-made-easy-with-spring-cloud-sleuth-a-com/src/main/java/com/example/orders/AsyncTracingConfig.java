package com.example.orders;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;
import org.springframework.core.task.support.ContextPropagatingTaskDecorator;

@Configuration
class AsyncTracingConfig {

    // Copies the current trace to the thread that runs the @Async method
    @Bean
    TaskDecorator tracingTaskDecorator() {
        return new ContextPropagatingTaskDecorator();
    }
}
