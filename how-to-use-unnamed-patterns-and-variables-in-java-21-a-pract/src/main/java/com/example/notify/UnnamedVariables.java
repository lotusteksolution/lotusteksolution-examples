package com.example.notify;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;
import java.util.concurrent.Semaphore;

public class UnnamedVariables {

    /** catch: the exception type already says everything. */
    public int parseRetries(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException _) {
            return fallback;
        }
    }

    /** Lambda with two parameters: Map.forEach passes a key we do not need. */
    public List<String> metadataValues(Map<String, Object> metadata) {
        List<String> values = new ArrayList<>();
        metadata.forEach((_, value) -> values.add(String.valueOf(value)));
        return values;
    }

    /** Lambda with one parameter: the new list does not depend on the key. */
    public Map<String, List<String>> subjectsBySender(List<Notification.Email> emails) {
        Map<String, List<String>> result = new TreeMap<>();
        for (var email : emails) {
            result.computeIfAbsent(email.sender(), _ -> new ArrayList<>()).add(email.subject());
        }
        return result;
    }

    /** Loop: we only care that there is one more element. */
    public int count(Iterable<Notification> notifications) {
        int total = 0;
        for (Notification _ : notifications) {
            total++;
        }
        return total;
    }

    /** Local variable: the queue holds id, priority, region, id, priority, region... */
    public List<String> idsOnly(Queue<String> flatQueue) {
        List<String> ids = new ArrayList<>();
        while (flatQueue.size() >= 3) {
            ids.add(flatQueue.remove());
            var _ = flatQueue.remove(); // priority
            var _ = flatQueue.remove(); // region
        }
        return ids;
    }

    /** try-with-resources: the permit has no name, but it is still released. */
    public void sendWithPermit(Semaphore permits, Runnable send) {
        permits.acquireUninterruptibly();
        try (Permit _ = permits::release) {
            send.run();
        }
    }

    interface Permit extends AutoCloseable {
        @Override
        void close();
    }
}
