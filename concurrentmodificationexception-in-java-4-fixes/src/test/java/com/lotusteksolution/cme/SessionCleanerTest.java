package com.lotusteksolution.cme;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SessionCleanerTest {

    private List<Session> sampleSessions() {
        return new ArrayList<>(List.of(
                new Session("s1", true),
                new Session("s2", false),
                new Session("s3", true),
                new Session("s4", false)
        ));
    }

    @Test
    void forEachRemoveThrowsConcurrentModificationException() {
        List<Session> sessions = sampleSessions();

        assertThrows(
                ConcurrentModificationException.class,
                () -> SessionCleaner.removeBroken(sessions)
        );
    }

    @Test
    void removingSecondToLastElementSilentlySkipsLastElement() {
        List<Session> sessions = new ArrayList<>(List.of(
                new Session("s1", false),
                new Session("s2", true),
                new Session("s3", true)
        ));

        // Does NOT throw: removing s2 shrinks size to 2, so cursor == size ends the loop early.
        SessionCleaner.removeBroken(sessions);

        // s3 was never checked and stays in the list even though it is expired!
        assertEquals(List.of("s1", "s3"), sessions.stream().map(Session::id).toList());
    }

    @Test
    void fix1IteratorRemoveSupportsEarlyExit() {
        List<Session> sessions = sampleSessions();

        int removed = SessionCleaner.removeWithIterator(sessions, 1);

        assertEquals(1, removed);
        assertEquals(List.of("s2", "s3", "s4"), sessions.stream().map(Session::id).toList());
    }

    @Test
    void fix1IteratorRemoveRemovesAllWhenLimitAllows() {
        List<Session> sessions = new ArrayList<>(List.of(
                new Session("s1", false),
                new Session("s2", true),
                new Session("s3", true)
        ));

        int removed = SessionCleaner.removeWithIterator(sessions, Integer.MAX_VALUE);

        assertEquals(2, removed);
        assertEquals(List.of("s1"), sessions.stream().map(Session::id).toList());
    }

    @Test
    void fix2CollectThenRemoveAllRemovesAllExpired() {
        List<Session> sessions = sampleSessions();

        SessionCleaner.removeAfterLoop(sessions);

        assertEquals(List.of("s2", "s4"), sessions.stream().map(Session::id).toList());
    }

    @Test
    void fix3RemoveIfMutatesInPlace() {
        List<Session> sessions = sampleSessions();

        boolean changed = SessionCleaner.removeWithRemoveIf(sessions);

        assertTrue(changed);
        assertEquals(List.of("s2", "s4"), sessions.stream().map(Session::id).toList());
    }

    @Test
    void fix4StreamFilterLeavesOriginalUnchanged() {
        List<Session> original = sampleSessions();

        List<Session> active = SessionCleaner.keepActiveWithStream(original);

        assertEquals(4, original.size());
        assertEquals(List.of("s2", "s4"), active.stream().map(Session::id).toList());
        assertThrows(UnsupportedOperationException.class, () -> active.add(new Session("s5", false)));
    }

    @Test
    void copyOnWriteArrayListAllowsConcurrentReadAndWrite() throws Exception {
        ConcurrentSessionStore store = new ConcurrentSessionStore();
        for (int i = 0; i < 100; i++) {
            store.registerListener(new Session("init-" + i, i % 2 == 0));
        }

        CountDownLatch start = new CountDownLatch(1);
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            Future<?> writer = pool.submit(() -> {
                start.await();
                for (int i = 0; i < 50; i++) {
                    store.registerListener(new Session("new-" + i, false));
                }
                store.removeExpiredListeners();
                return null;
            });

            Future<Integer> reader = pool.submit(() -> {
                start.await();
                int reads = 0;
                for (int i = 0; i < 20; i++) {
                    reads += store.snapshotListenerIds().size();
                }
                return reads;
            });

            start.countDown();
            writer.get(5, TimeUnit.SECONDS);
            assertTrue(reader.get(5, TimeUnit.SECONDS) > 0);
        }

        assertEquals(100, store.snapshotListenerIds().size());
    }

    @Test
    void copyOnWriteIteratorDoesNotSupportRemove() {
        CopyOnWriteArrayList<Session> list = new CopyOnWriteArrayList<>(sampleSessions());
        Iterator<Session> iterator = list.iterator();
        iterator.next();

        assertThrows(UnsupportedOperationException.class, iterator::remove);
    }

    @Test
    void concurrentHashMapAllowsConcurrentIterationAndEviction() throws Exception {
        ConcurrentSessionStore store = new ConcurrentSessionStore();
        for (int i = 0; i < 200; i++) {
            store.putSession(new Session("s-" + i, i % 2 == 0));
        }

        CountDownLatch start = new CountDownLatch(1);
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            Future<?> writer = pool.submit(() -> {
                start.await();
                for (int i = 200; i < 300; i++) {
                    store.putSession(new Session("s-" + i, false));
                }
                store.evictExpiredFromMap();
                return null;
            });

            Future<Integer> reader = pool.submit(() -> {
                start.await();
                int sum = 0;
                for (int i = 0; i < 20; i++) {
                    sum += store.countActiveInMap();
                }
                return sum;
            });

            start.countDown();
            writer.get(5, TimeUnit.SECONDS);
            assertTrue(reader.get(5, TimeUnit.SECONDS) > 0);
        }

        assertEquals(200, store.countActiveInMap());
    }

    @Test
    void synchronizedListStillThrowsWhenMutatedDuringForEach() {
        List<Session> synced = Collections.synchronizedList(sampleSessions());

        assertThrows(ConcurrentModificationException.class, () -> {
            for (Session session : synced) {
                if (session.expired()) {
                    synced.remove(session);
                }
            }
        });
    }

    @Test
    void synchronizedListSafeReadRequiresLockingAroundLoop() throws Exception {
        ConcurrentSessionStore store = new ConcurrentSessionStore();
        CountDownLatch start = new CountDownLatch(1);
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            Future<?> writer = pool.submit(() -> {
                start.await();
                for (int i = 0; i < 100; i++) {
                    store.recordHistory(new Session("h-" + i, false));
                }
                return null;
            });

            Future<Integer> reader = pool.submit(() -> {
                start.await();
                int total = 0;
                for (int i = 0; i < 20; i++) {
                    total += store.readHistorySafely().size();
                }
                return total;
            });

            start.countDown();
            writer.get(5, TimeUnit.SECONDS);
            assertTrue(reader.get(5, TimeUnit.SECONDS) >= 0);
        }

        assertEquals(100, store.readHistorySafely().size());
    }

    @Test
    void subListThrowsWhenBackingListChangesStructurally() {
        List<Session> sessions = sampleSessions();
        List<Session> window = sessions.subList(0, 2);

        sessions.add(new Session("s5", false));

        assertThrows(ConcurrentModificationException.class, window::size);
    }
}
