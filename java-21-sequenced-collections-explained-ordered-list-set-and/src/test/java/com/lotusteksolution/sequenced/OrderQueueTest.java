package com.lotusteksolution.sequenced;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ConcurrentModificationException;
import java.util.List;
import org.junit.jupiter.api.Test;

class OrderQueueTest {

    private static Order order(String id) {
        return new Order(id, new BigDecimal("99.90"));
    }

    @Test
    void addFirstServesUrgentOrdersBackwards() {
        NaiveOrderQueue queue = new NaiveOrderQueue();
        queue.add(order("N1"));
        queue.addUrgent(order("U1"));
        queue.addUrgent(order("U2"));

        assertEquals("U2", queue.processNext().id()); // U1 has waited longer!
        assertEquals("U1", queue.processNext().id());
        assertEquals("N1", queue.processNext().id());
    }

    @Test
    void twoLanesKeepUrgentOrdersInArrivalOrder() {
        OrderQueue queue = new OrderQueue();
        queue.add(order("N1"));
        queue.addUrgent(order("U1"));
        queue.addUrgent(order("U2"));

        assertEquals("U1", queue.processNext().orElseThrow().id());
        assertEquals("U2", queue.processNext().orElseThrow().id());
        assertEquals("N1", queue.processNext().orElseThrow().id());
        assertTrue(queue.processNext().isEmpty());
    }

    @Test
    void reversedIsALiveViewAndCopyOfIsASnapshot() {
        OrderQueue queue = new OrderQueue();
        queue.add(order("A"));
        queue.add(order("B"));
        queue.processNext();

        List<Order> live = queue.liveAudit();
        List<Order> snapshot = queue.auditSnapshot();
        queue.processNext();

        assertEquals(List.of("B", "A"), live.stream().map(Order::id).toList());
        assertEquals(List.of("A"), snapshot.stream().map(Order::id).toList());
    }

    @Test
    void processingWhileLoopingOverTheLiveViewFails() {
        OrderQueue queue = new OrderQueue();
        for (String id : List.of("A", "B", "C", "D")) {
            queue.add(order(id));
        }
        queue.processNext();
        queue.processNext();

        assertThrows(ConcurrentModificationException.class, () -> {
            for (Order ignored : queue.liveAudit()) {
                queue.processNext();
            }
        });
    }

    @Test
    void clearingTheLiveViewErasesTheRealHistory() {
        OrderQueue queue = new OrderQueue();
        queue.add(order("A"));
        queue.processNext();

        queue.liveAudit().clear();

        assertTrue(queue.auditSnapshot().isEmpty());
    }
}
