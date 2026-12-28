package com.example.logs;

import module java.base;

public final class LogPipeline {

    private final MessageCipher cipher;
    private final int maxConcurrency;

    public LogPipeline(MessageCipher cipher, int maxConcurrency) {
        this.cipher = cipher;
        this.maxConcurrency = maxConcurrency;
    }

    public List<ProcessedEvent> process(String batchId, List<LogEvent> events) {
        return events.stream()
                .gather(Gatherers.mapConcurrent(maxConcurrency, event ->
                        ScopedValue.where(Classifier.BATCH_ID, batchId)
                                .call(() -> handle(event))))
                .toList();
    }

    private ProcessedEvent handle(LogEvent event) {
        return new ProcessedEvent(
                Classifier.classify(event),
                cipher.encrypt(event.message()));
    }
}
