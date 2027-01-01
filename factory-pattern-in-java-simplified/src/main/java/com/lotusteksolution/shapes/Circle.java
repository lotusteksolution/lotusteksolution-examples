package com.lotusteksolution.shapes;

public record Circle(double radius) implements Shape {
    public Circle {
        Sizes.requirePositive("radius", radius);
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }
}
