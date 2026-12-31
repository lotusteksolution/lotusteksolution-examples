package com.lotusteksolution.sequenced;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.SequencedCollection;

public class OrderQueue {

    private final SequencedCollection<Order> urgent = new ArrayDeque<>();
    private final SequencedCollection<Order> normal = new ArrayDeque<>();
    private final List<Order> processed = new ArrayList<>();

    public void add(Order order) {
        normal.addLast(order);
    }

    public void addUrgent(Order order) {
        urgent.addLast(order);
    }

    public Optional<Order> processNext() {
        SequencedCollection<Order> lane = urgent.isEmpty() ? normal : urgent;
        if (lane.isEmpty()) {
            return Optional.empty();
        }
        Order next = lane.removeFirst();
        processed.addLast(next);
        return Optional.of(next);
    }

    /** A live view: it changes whenever another order is processed. */
    public List<Order> liveAudit() {
        return processed.reversed();
    }

    /** A snapshot, newest first: safe to return, store or loop over. */
    public List<Order> auditSnapshot() {
        return List.copyOf(processed.reversed());
    }
}
