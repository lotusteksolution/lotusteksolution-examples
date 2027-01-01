package com.lotusteksolution.cme;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ConcurrentSessionStore {

    private final CopyOnWriteArrayList<Session> listeners = new CopyOnWriteArrayList<>();
    private final ConcurrentHashMap<String, Session> activeById = new ConcurrentHashMap<>();
    private final List<Session> syncedHistory = Collections.synchronizedList(new ArrayList<>());

    public void registerListener(Session session) {
        listeners.add(session);
    }

    public boolean removeExpiredListeners() {
        return listeners.removeIf(Session::expired);
    }

    public List<String> snapshotListenerIds() {
        List<String> ids = new ArrayList<>();
        for (Session session : listeners) {
            ids.add(session.id());
        }
        return ids;
    }

    public void putSession(Session session) {
        activeById.put(session.id(), session);
    }

    public int countActiveInMap() {
        int active = 0;
        for (Session session : activeById.values()) {
            if (!session.expired()) {
                active++;
            }
        }
        return active;
    }

    public boolean evictExpiredFromMap() {
        return activeById.entrySet().removeIf(entry -> entry.getValue().expired());
    }

    public void recordHistory(Session session) {
        syncedHistory.add(session);
    }

    // Iterating a synchronizedList still requires locking on the wrapper itself.
    public List<String> readHistorySafely() {
        synchronized (syncedHistory) {
            List<String> ids = new ArrayList<>(syncedHistory.size());
            for (Session session : syncedHistory) {
                ids.add(session.id());
            }
            return ids;
        }
    }
}
