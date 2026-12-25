package com.lotustek.patterns;

import static com.lotustek.patterns.ExactConversions.fitsInInt;

public final class GridMapper {

    private GridMapper() {
    }

    public static String cell(Object shape) {
        return switch (shape) {
            case Point(long x, long y) when fitsInInt(x) && fitsInInt(y)
                    -> "cell " + (int) x + "," + (int) y;
            case Point p -> "off-grid";
            default -> "not a point";
        };
    }
}
