package com.lotusteksolution.switches;

/** Type checks on plain Java 17: instanceof patterns, no preview flag. */
public class TypeNames {

    public static String describe(Object value) {
        if (value == null) {
            return "Null value";
        }
        if (value instanceof String s && s.length() > 20) {
            return "Long string starting with " + s.substring(0, 20);
        }
        if (value instanceof String s) {
            return "String of length " + s.length();
        }
        if (value instanceof Integer i) {
            return "Integer value " + i;
        }
        return "Unknown type";
    }
}
