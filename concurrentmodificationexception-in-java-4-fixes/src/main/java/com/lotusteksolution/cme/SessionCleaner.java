package com.lotusteksolution.cme;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public final class SessionCleaner {

    private SessionCleaner() {
    }

    // Broken: calls List.remove() while a fail-fast for-each iterator is open.
    public static void removeBroken(List<Session> sessions) {
        for (Session session : sessions) {
            if (session.expired()) {
                sessions.remove(session);
            }
        }
    }

    // Fix 1: remove through the Iterator itself (supports side effects and early exit).
    public static int removeWithIterator(List<Session> sessions, int maxToRemove) {
        int removed = 0;
        Iterator<Session> iterator = sessions.iterator();
        while (iterator.hasNext() && removed < maxToRemove) {
            Session session = iterator.next();
            if (session.expired()) {
                iterator.remove();
                removed++;
            }
        }
        return removed;
    }

    // Fix 2: collect matches first, then removeAll() after the loop ends.
    public static void removeAfterLoop(List<Session> sessions) {
        Set<Session> toRemove = new HashSet<>();
        for (Session session : sessions) {
            if (session.expired()) {
                toRemove.add(session);
            }
        }
        sessions.removeAll(toRemove);
    }

    // Fix 3: removeIf() mutates in place in a single pass on ArrayList.
    public static boolean removeWithRemoveIf(List<Session> sessions) {
        return sessions.removeIf(Session::expired);
    }

    // Fix 4: stream().filter() builds a new unmodifiable list without mutating the input.
    public static List<Session> keepActiveWithStream(List<Session> sessions) {
        return sessions.stream()
                .filter(session -> !session.expired())
                .toList();
    }
}
