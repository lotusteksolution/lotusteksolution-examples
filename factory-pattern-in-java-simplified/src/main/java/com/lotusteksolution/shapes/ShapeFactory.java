package com.lotusteksolution.shapes;

public final class ShapeFactory {
    private ShapeFactory() {
    }

    public static Shape create(ShapeType type, double... sizes) {
        if (sizes.length != type.sizeCount()) {
            throw new IllegalArgumentException(
                    type + " needs " + type.sizeCount() + " size(s), got " + sizes.length);
        }
        return switch (type) {
            case CIRCLE -> new Circle(sizes[0]);
            case RECTANGLE -> new Rectangle(sizes[0], sizes[1]);
            case SQUARE -> new Square(sizes[0]);
        };
    }
}
