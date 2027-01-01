package com.lotusteksolution.shapes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.lotusteksolution.before.StringShapeFactory;
import java.util.Locale;
import org.junit.jupiter.api.Test;

class ShapeFactoryTest {

    @Test
    void createsEachShapeWithItsSizes() {
        assertEquals(new Circle(2), ShapeFactory.create(ShapeType.CIRCLE, 2));
        assertEquals(new Rectangle(3, 4), ShapeFactory.create(ShapeType.RECTANGLE, 3, 4));
        assertEquals(new Square(5), ShapeFactory.create(ShapeType.SQUARE, 5));
    }

    @Test
    void parsesALineOfText() {
        assertEquals(new Rectangle(3, 4), FactoryPatternDemo.parse(" Rectangle 3 4 "));
    }

    @Test
    void wrongNumberOfSizesSaysWhatIsMissing() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> ShapeFactory.create(ShapeType.RECTANGLE, 3));
        assertEquals("RECTANGLE needs 2 size(s), got 1", error.getMessage());
    }

    @Test
    void badSizesNeverBecomeAShape() {
        assertThrows(IllegalArgumentException.class, () -> ShapeFactory.create(ShapeType.CIRCLE, -2));
        assertThrows(IllegalArgumentException.class, () -> ShapeFactory.create(ShapeType.CIRCLE, Double.NaN));
    }

    @Test
    void unknownAndNullTypesFailWithTheAllowedValues() {
        var error = assertThrows(IllegalArgumentException.class, () -> ShapeType.from("cirlce"));
        assertEquals("Unknown shape type: cirlce. Use one of [CIRCLE, RECTANGLE, SQUARE]", error.getMessage());
        assertThrows(IllegalArgumentException.class, () -> ShapeType.from(null));
        assertNull(new StringShapeFactory().getShape(null)); // the old factory passes the null on
    }

    @Test
    void turkishLocaleBreaksTheOldFactoryOnly() {
        Locale before = Locale.getDefault();
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        try {
            assertThrows(IllegalArgumentException.class, () -> new StringShapeFactory().getShape("CIRCLE"));
            assertEquals(ShapeType.CIRCLE, ShapeType.from("circle"));
            assertEquals(ShapeType.CIRCLE, ShapeType.from("CIRCLE"));
        } finally {
            Locale.setDefault(before);
        }
    }
}
