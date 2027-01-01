package com.lotusteksolution.shapes;

public record Square(double side) implements Shape {
    public Square {
        Sizes.requirePositive("side", side);
    }

    @Override
    public double area() {
        return side * side;
    }
}
