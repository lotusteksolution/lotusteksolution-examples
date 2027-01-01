package com.lotusteksolution.shapes;

final class Sizes {
    private Sizes() {
    }

    static void requirePositive(String name, double value) {
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException(name + " must be a positive number, got " + value);
        }
    }
}
