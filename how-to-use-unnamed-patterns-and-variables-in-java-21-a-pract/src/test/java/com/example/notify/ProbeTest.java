package com.example.notify;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/** Uses a record with a counting accessor to probe what a record pattern really calls. */
class ProbeTest {

    private static final AtomicInteger CALLS = new AtomicInteger();

    record Probe(String id, String body) {
        @Override
        public String body() {
            CALLS.incrementAndGet();
            return body;
        }
    }

    @Test
    void unnamedComponentIsStillRead() {
        Object probe = new Probe("p1", "text");

        assertTrue(probe instanceof Probe(String _, _));

        assertEquals(1, CALLS.get());
    }
}
