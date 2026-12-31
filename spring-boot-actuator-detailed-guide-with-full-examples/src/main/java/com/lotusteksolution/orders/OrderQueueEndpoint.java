package com.lotusteksolution.orders;

import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.boot.actuate.endpoint.annotation.WriteOperation;
import org.springframework.stereotype.Component;

@Component
@Endpoint(id = "orderqueue")
public class OrderQueueEndpoint {

    private final OrderQueue queue;

    public OrderQueueEndpoint(OrderQueue queue) {
        this.queue = queue;
    }

    @ReadOperation
    public QueueStatus status() {
        return new QueueStatus(queue.size(), queue.isPaused());
    }

    @WriteOperation
    public QueueStatus setPaused(boolean paused) {
        queue.setPaused(paused);
        return status();
    }

    public record QueueStatus(int waiting, boolean paused) {
    }
}
