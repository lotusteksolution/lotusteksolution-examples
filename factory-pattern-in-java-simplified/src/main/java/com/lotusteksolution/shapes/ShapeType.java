package com.lotusteksolution.shapes;

import java.util.Arrays;

public enum ShapeType {
    CIRCLE(1),
    RECTANGLE(2),
    SQUARE(1);

    private final int sizeCount;

    ShapeType(int sizeCount) {
        this.sizeCount = sizeCount;
    }

    public int sizeCount() {
        return sizeCount;
    }

    /** Turns outside text (a file, a form, a URL) into a type, once, at the edge of the app. */
    public static ShapeType from(String text) {
        for (ShapeType type : values()) {
            if (text != null && type.name().equalsIgnoreCase(text.strip())) {
                return type;
            }
        }
        throw new IllegalArgumentException(
                "Unknown shape type: " + text + ". Use one of " + Arrays.toString(values()));
    }
}
