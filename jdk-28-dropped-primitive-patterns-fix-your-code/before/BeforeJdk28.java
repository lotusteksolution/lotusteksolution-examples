// REFERENCE ONLY - not part of the Maven build.
// This is the code as it was written against the primitive patterns preview
// (javac --release 23..27 --enable-preview). It does not compile on JDK 28 EA build 27+.
package com.lotustek.patterns;

final class BeforeJdk28 {

    static String cell(Object shape) {
        return switch (shape) {
            case Point(int x, int y) -> "cell " + x + "," + y;
            case Point p -> "off-grid";
            default -> "not a point";
        };
    }

    static String encode(double reading) {
        if (reading instanceof float f) {
            return "float:" + f;
        }
        return "double:" + reading;
    }

    static String classify(int status) {
        return switch (status) {
            case 200 -> "OK";
            case int code when code < 400 -> "Redirect or info";
            case int code when code < 500 -> "Client error";
            case int code -> "Server error";
        };
    }
}
