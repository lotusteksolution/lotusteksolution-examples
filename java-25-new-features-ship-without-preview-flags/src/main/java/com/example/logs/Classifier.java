package com.example.logs;

public final class Classifier {

    public static final ScopedValue<String> BATCH_ID = ScopedValue.newInstance();

    private Classifier() {}

    static String classify(LogEvent event) {
        String batch = BATCH_ID.orElse("no-batch");
        return switch (event) {
            case LogEvent(var source, var level, _, _) when level == Level.ERROR ->
                    batch + " CRITICAL " + source;
            case LogEvent(var source, var level, _, _) when level == Level.WARN ->
                    batch + " WARNING " + source;
            case LogEvent(var source, _, _, _) ->
                    batch + " OK " + source;
        };
    }
}
