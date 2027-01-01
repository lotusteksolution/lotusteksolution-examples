package com.lotustek.lambda;

public record AppConfig(
        String environment,
        String dbHost,
        String dbPassword,
        int maxRetries) {

    public String toSafeJson() {
        return """
                {"environment":"%s","dbHost":"%s","maxRetries":%d,"credentialsLoaded":%b}"""
                .formatted(
                        escapeJson(environment),
                        escapeJson(dbHost),
                        maxRetries,
                        dbPassword != null && !dbPassword.isBlank());
    }

    @Override
    public String toString() {
        return "AppConfig[environment=%s, dbHost=%s, dbPassword=***, maxRetries=%d]"
                .formatted(environment, dbHost, maxRetries);
    }

    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
