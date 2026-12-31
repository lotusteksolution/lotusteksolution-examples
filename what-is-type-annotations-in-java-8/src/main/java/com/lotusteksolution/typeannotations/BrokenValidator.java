package com.lotusteksolution.typeannotations;

import java.lang.reflect.Field;

/** The version found in many tutorials. It compiles, runs, and never reports anything. */
public final class BrokenValidator {

    private BrokenValidator() {
    }

    public static void validate(Object target) throws IllegalAccessException {
        for (Field field : target.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            // Asks the field declaration, but the annotation is stored on the field's type
            if (field.isAnnotationPresent(NonNull.class) && field.get(target) == null) {
                throw new IllegalStateException(field.getName() + " must not be null");
            }
        }
    }
}
