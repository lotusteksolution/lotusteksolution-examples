package com.lotusteksolution.aiobs;

public record SentimentRequest(String text, String channel) {

    public String normalizedChannel() {
        if (channel == null || channel.isBlank()) {
            return "web";
        }
        return switch (channel.trim().toLowerCase()) {
            case "web", "mobile", "support", "email" -> channel.trim().toLowerCase();
            default -> "other";
        };
    }
}
