package com.lotusteksolution.typeannotations;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.AnnotatedArrayType;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ValidatorTest {

    private final Customer noName = new Customer(null, List.of(), Map.of());

    @Test
    void brokenValidatorAcceptsNull() {
        assertDoesNotThrow(() -> BrokenValidator.validate(noName));
    }

    @Test
    void annotationIsOnTheTypeNotOnTheField() throws Exception {
        Field name = Customer.class.getDeclaredField("name");

        assertFalse(name.isAnnotationPresent(NonNull.class));
        assertTrue(name.getAnnotatedType().isAnnotationPresent(NonNull.class));
    }

    @Test
    void typeUseValidatorReportsNullField() {
        assertEquals(List.of("name must not be null"), TypeUseValidator.validate(noName));
    }

    @Test
    void typeUseValidatorLooksInsideListsAndMaps() {
        Customer customer = new Customer("Ann",
                Arrays.asList("ann@example.com", null),
                Map.of("billing", Arrays.asList("vip", null)));

        assertEquals(
                List.of("emails[1] must not be null", "tagsByGroup[billing][1] must not be null"),
                TypeUseValidator.validate(customer));
    }

    @Test
    void validCustomerHasNoProblems() {
        Customer customer = new Customer("Ann", List.of("ann@example.com"), Map.of());

        assertEquals(List.of(), TypeUseValidator.validate(customer));
    }

    static class ArrayFields {
        @NonNull String[] elementsNotNull;
        String @NonNull [] arrayNotNull;
    }

    @Test
    void arrayPositionDecidesWhatMustNotBeNull() {
        ArrayFields bothNull = new ArrayFields();
        assertEquals(List.of("arrayNotNull must not be null"), TypeUseValidator.validate(bothNull));

        ArrayFields nullElements = new ArrayFields();
        nullElements.elementsNotNull = new String[] {null};
        nullElements.arrayNotNull = new String[] {null};
        assertEquals(List.of("elementsNotNull[0] must not be null"), TypeUseValidator.validate(nullElements));
    }

    @Target(ElementType.TYPE_USE) // no @Retention
    @interface Forgotten {
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.FIELD, ElementType.TYPE_USE})
    @interface Both {
    }

    static class Holder {
        @Forgotten String forgotten;
        @Both String[] both;
    }

    @Test
    void withoutRuntimeRetentionNothingIsVisible() throws Exception {
        Field field = Holder.class.getDeclaredField("forgotten");

        assertEquals(0, field.getAnnotatedType().getAnnotations().length);
    }

    @Test
    void fieldPlusTypeUseLandsInTwoPlaces() throws Exception {
        Field field = Holder.class.getDeclaredField("both");
        AnnotatedArrayType type = (AnnotatedArrayType) field.getAnnotatedType();

        assertTrue(field.isAnnotationPresent(Both.class));  // the field
        assertFalse(type.isAnnotationPresent(Both.class));  // not the array type
        assertTrue(type.getAnnotatedGenericComponentType().isAnnotationPresent(Both.class)); // the elements
    }
}
