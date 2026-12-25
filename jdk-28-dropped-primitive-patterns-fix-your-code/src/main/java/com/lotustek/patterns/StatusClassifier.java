package com.lotustek.patterns;

public final class StatusClassifier {

    private StatusClassifier() {
    }

    /** Option 1: an if/else chain on the int. */
    public static String classify(int status) {
        if (status == 200) {
            return "OK";
        }
        if (status < 400) {
            return "Redirect or info";
        }
        if (status < 500) {
            return "Client error";
        }
        return "Server error";
    }

    /** Option 2: box the selector so a type pattern on Integer is legal. */
    public static String classifyBoxed(int status) {
        Integer code = status;
        return switch (code) {
            case 200 -> "OK";
            case Integer c when c < 400 -> "Redirect or info";
            case Integer c when c < 500 -> "Client error";
            case Integer c -> "Server error";
        };
    }
}
