package com.lotusteksolution.orders;

import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OrderQueue {

    private final BlockingQueue<String> orders;
    private final Counter accepted;
    private final Counter rejected;
    private volatile boolean paused;

    public OrderQueue(@Value("${orders.queue.capacity}") int capacity, MeterRegistry registry) {
        this.orders = new LinkedBlockingQueue<>(capacity);
        this.accepted = Counter.builder("orders.received")
                .description("Orders sent to this instance")
                .tag("result", "accepted")
                .register(registry);
        this.rejected = Counter.builder("orders.received")
                .description("Orders sent to this instance")
                .tag("result", "rejected")
                .register(registry);
        Gauge.builder("orders.queue.size", orders, BlockingQueue::size)
                .description("Orders waiting to be packed")
                .register(registry);
    }

    public boolean add(String item) {
        boolean added = !paused && orders.offer(item);
        (added ? accepted : rejected).increment();
        return added;
    }

    public Optional<String> next() {
        return Optional.ofNullable(orders.poll());
    }

    public int size() {
        return orders.size();
    }

    public boolean isFull() {
        return orders.remainingCapacity() == 0;
    }

    public boolean isPaused() {
        return paused;
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }
}
