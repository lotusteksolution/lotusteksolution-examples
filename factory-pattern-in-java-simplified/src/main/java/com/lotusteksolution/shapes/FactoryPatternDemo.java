package com.lotusteksolution.shapes;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class FactoryPatternDemo {
    public static void main(String[] args) {
        List<String> lines = List.of("circle 2", "Rectangle 3 4", "SQUARE 5");

        for (String line : lines) {
            Shape shape = parse(line);
            System.out.println(shape + " area=" + String.format(Locale.ROOT, "%.2f", shape.area()));
        }
    }

    static Shape parse(String line) {
        String[] parts = line.strip().split("\\s+");
        double[] sizes = Arrays.stream(parts).skip(1).mapToDouble(Double::parseDouble).toArray();
        return ShapeFactory.create(ShapeType.from(parts[0]), sizes);
    }
}
