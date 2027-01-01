package com.lotusteksolution.shapes;

public record Rectangle(double width, double height) implements Shape {
    public Rectangle {
        Sizes.requirePositive("width", width);
        Sizes.requirePositive("height", height);
    }

    @Override
    public double area() {
        return width * height;
    }
}
