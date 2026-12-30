package com.example.notify;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.notify.Notification.Email;
import com.example.notify.Notification.Sms;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Semaphore;
import org.junit.jupiter.api.Test;

class UnnamedVariablesTest {

    private final UnnamedVariables code = new UnnamedVariables();

    @Test
    void catchBlock() {
        assertEquals(5, code.parseRetries("5", 3));
        assertEquals(3, code.parseRetries("five", 3));
    }

    @Test
    void lambdas() {
        assertEquals(List.of("60"), code.metadataValues(Map.of("ttl", 60)));
        assertEquals(
                Map.of("a@example.com", List.of("One", "Two")),
                code.subjectsBySender(List.of(
                        new Email("a@example.com", "One", ""),
                        new Email("a@example.com", "Two", ""))));
    }

    @Test
    void loopAndLocals() {
        assertEquals(2, code.count(List.of(new Sms("1", "a"), new Sms("2", "b"))));
        var queue = new ArrayDeque<>(List.of("n1", "high", "eu", "n2", "low", "us"));
        assertEquals(List.of("n1", "n2"), code.idsOnly(queue));
    }

    @Test
    void unnamedResourceIsStillClosed() {
        var permits = new Semaphore(1);

        assertThrows(IllegalStateException.class, () -> code.sendWithPermit(permits, () -> {
            assertEquals(0, permits.availablePermits());
            throw new IllegalStateException("gateway down");
        }));

        assertEquals(1, permits.availablePermits());
    }
}
