package com.lotusteksolution.aiobs;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class SentimentService {

    private static final String SYSTEM_PROMPT = """
            Classify the sentiment of the customer message.
            Respond strictly as JSON with fields:
            label (POSITIVE, NEGATIVE, or NEUTRAL),
            confidence (0.0 to 1.0),
            summary (one short sentence).
            """;

    private final ChatClient chatClient;
    private final ObservationRegistry observationRegistry;
    private final MeterRegistry meterRegistry;

    public SentimentService(
            ChatClient.Builder chatClientBuilder,
            ObservationRegistry observationRegistry,
            MeterRegistry meterRegistry) {
        this.chatClient = chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .build();
        this.observationRegistry = observationRegistry;
        this.meterRegistry = meterRegistry;
    }

    public SentimentResult analyze(SentimentRequest request) {
        String channel = request.normalizedChannel();
        int textLength = request.text().length();

        return Observation.createNotStarted("sentiment.analysis", this.observationRegistry)
                .lowCardinalityKeyValue("channel", channel)
                .highCardinalityKeyValue("text.length", String.valueOf(textLength))
                .observe(() -> {
                    SentimentResult result = this.chatClient.prompt()
                            .user(request.text())
                            .call()
                            .entity(SentimentResult.class);

                    if (result == null) {
                        throw new IllegalStateException("AI model returned an empty sentiment result");
                    }

                    this.meterRegistry.counter(
                                    "sentiment.predictions",
                                    "channel", channel,
                                    "label", result.label().toUpperCase())
                            .increment();

                    return result;
                });
    }
}
