package com.lotusteksolution.sequenced;

import java.util.ArrayDeque;
import java.util.SequencedCollection;

/** Looks right, but serves urgent orders backwards. Kept to show the bug. */
public class NaiveOrderQueue {

    private final SequencedCollection<Order> orders = new ArrayDeque<>();

    public void add(Order order) {
        orders.addLast(order);
    }

    public void addUrgent(Order order) {
        orders.addFirst(order);
    }

    public Order processNext() {
        return orders.removeFirst();
    }
}
