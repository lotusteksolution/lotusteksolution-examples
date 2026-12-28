package com.example.logs;

public record LogEvent(String source, Level level, String message, long timestamp) {}
