package com.lotustek.patterns;

import static com.lotustek.patterns.ExactConversions.fitsInFloat;

public final class ReadingEncoder {

    private ReadingEncoder() {
    }

    /** Stores a reading as a float when no precision is lost, otherwise as a double. */
    public static String encode(double reading) {
        if (fitsInFloat(reading)) {
            float f = (float) reading;
            return "float:" + f;
        }
        return "double:" + reading;
    }
}
