package com.example.notify;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.notify.Notification.Email;
import com.example.notify.Notification.Sms;
import org.junit.jupiter.api.Test;

class EnvelopeMatcherTest {

    private final EnvelopeMatcher matcher = new EnvelopeMatcher();
    private final Envelope email = new Envelope("1", new Email("a@example.com", "Hi", "Hello"));
    private final Envelope sms = new Envelope("2", new Sms("+15550100", "Hello"));
    private final Envelope empty = new Envelope("3", null);

    @Test
    void underscoreVarAndDeclaredTypeMatchEverythingEvenNull() {
        for (Envelope e : new Envelope[] {email, sms, empty}) {
            assertTrue(matcher.matchesUnnamedPattern(e));
            assertTrue(matcher.matchesVar(e));
            assertTrue(matcher.matchesDeclaredType(e));
        }
    }

    @Test
    void narrowerTypeStillChecksTheTypeAndRejectsNull() {
        assertTrue(matcher.matchesEmailOnly(email));
        assertFalse(matcher.matchesEmailOnly(sms));
        assertFalse(matcher.matchesEmailOnly(empty));
    }

    record Report(String id, String body) {
        @Override
        public String body() {
            throw new IllegalStateException("body not loaded");
        }
    }

    @Test
    void underscoreDoesNotSkipTheAccessor() {
        Object report = new Report("r1", "text");

        var error = assertThrows(MatchException.class, () -> {
            if (report instanceof Report(String id, _)) {
                System.out.println(id);
            }
        });

        assertEquals("body not loaded", error.getCause().getMessage());
    }
}
