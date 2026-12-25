package com.lotustek.patterns;

/**
 * Plain-Java replacements for the "does this value fit?" test that
 * primitive patterns used to do for us.
 */
public final class ExactConversions {

    private ExactConversions() {
    }

    /** True when the long survives a round trip through int. */
    public static boolean fitsInInt(long value) {
        return (int) value == value;
    }

    /**
     * True when the double survives a round trip through float.
     * Double.compare treats NaN as equal to NaN and keeps -0.0 apart from 0.0.
     */
    public static boolean fitsInFloat(double value) {
        return Double.compare((float) value, value) == 0;
    }

    /** Every int is exact as a double, so reuse the double check. */
    public static boolean fitsInFloat(int value) {
        return fitsInFloat((double) value);
    }
}
