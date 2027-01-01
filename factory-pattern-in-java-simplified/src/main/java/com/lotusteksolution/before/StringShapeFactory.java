package com.lotusteksolution.before;

import com.lotusteksolution.shapes.Circle;
import com.lotusteksolution.shapes.Rectangle;
import com.lotusteksolution.shapes.Shape;
import com.lotusteksolution.shapes.Square;

/** The version most tutorials teach. Kept here so the tests can show how it breaks. */
public class StringShapeFactory {

    public Shape getShape(String shapeType) {
        if (shapeType == null) {
            return null;
        }
        switch (shapeType.toLowerCase()) {
            case "circle":
                return new Circle(1);
            case "rectangle":
                return new Rectangle(1, 1);
            case "square":
                return new Square(1);
            default:
                throw new IllegalArgumentException("Unknown shape type: " + shapeType);
        }
    }
}
