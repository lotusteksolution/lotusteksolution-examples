package com.example.logs;

import module java.base;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LogPipelineTest {

    private final MessageCipher cipher = new MessageCipher(
            "test-master-secret".getBytes(StandardCharsets.UTF_8),
            "test-salt".getBytes(StandardCharsets.UTF_8));

    @Test
    void labelsEveryEventWithItsBatchAndKeepsTheOrder() {
        var events = List.of(
                new LogEvent("db", Level.ERROR, "Connection lost", 1L),
                new LogEvent("worker", Level.WARN, "High load", 2L),
                new LogEvent("api", Level.INFO, "Started", 3L));

        var result = new LogPipeline(cipher, 2).process("batch-7", events);

        assertEquals(
                List.of("batch-7 CRITICAL db", "batch-7 WARNING worker", "batch-7 OK api"),
                result.stream().map(ProcessedEvent::label).toList());
        assertEquals(
                List.of("Connection lost", "High load", "Started"),
                result.stream().map(e -> cipher.decrypt(e.encryptedMessage())).toList());
    }

    @Test
    void sameMessageNeverEncryptsToTheSameText() {
        assertNotEquals(cipher.encrypt("Started"), cipher.encrypt("Started"));
    }

    @Test
    void executorThreadsDoNotInheritScopedValues() throws Exception {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            boolean boundInTask = ScopedValue.where(Classifier.BATCH_ID, "batch-7")
                    .call(() -> executor.submit(() -> Classifier.BATCH_ID.isBound()).get());

            assertFalse(boundInTask);
        }
    }

    @Test
    void mapConcurrentThreadsDoNotInheritScopedValuesEither() {
        List<Boolean> bound = ScopedValue.where(Classifier.BATCH_ID, "batch-7")
                .call(() -> Stream.of(1, 2, 3)
                        .gather(Gatherers.mapConcurrent(2, _ -> Classifier.BATCH_ID.isBound()))
                        .toList());

        assertEquals(List.of(false, false, false), bound);
    }

    @Test
    void bindingEndsWithTheCall() {
        ScopedValue.where(Classifier.BATCH_ID, "batch-7")
                .run(() -> assertEquals("batch-7", Classifier.BATCH_ID.get()));

        assertFalse(Classifier.BATCH_ID.isBound());
    }
}
