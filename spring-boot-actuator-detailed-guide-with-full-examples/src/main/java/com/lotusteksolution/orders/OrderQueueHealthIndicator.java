package com.lotusteksolution.orders;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class OrderQueueHealthIndicator implements HealthIndicator {

    private final OrderQueue queue;

    public OrderQueueHealthIndicator(OrderQueue queue) {
        this.queue = queue;
    }

    @Override
    public Health health() {
        Health.Builder builder = queue.isFull() ? Health.down() : Health.up();
        return builder.withDetail("waiting", queue.size()).build();
    }
}
