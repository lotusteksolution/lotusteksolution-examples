package com.lotusteksolution.typeannotations;

import java.lang.reflect.AnnotatedArrayType;
import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public final class TypeUseValidator {

    private TypeUseValidator() {
    }

    public static List<String> validate(Object target) {
        List<String> problems = new ArrayList<>();
        for (Field field : target.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                continue;
            }
            check(field.getAnnotatedType(), read(field, target), field.getName(), problems);
        }
        return problems;
    }

    private static void check(AnnotatedType type, Object value, String path, List<String> problems) {
        if (value == null) {
            if (type.isAnnotationPresent(NonNull.class)) {
                problems.add(path + " must not be null");
            }
            return;
        }
        if (type instanceof AnnotatedArrayType arrayType && value instanceof Object[] array) {
            for (int i = 0; i < array.length; i++) {
                check(arrayType.getAnnotatedGenericComponentType(), array[i], path + "[" + i + "]", problems);
            }
        } else if (type instanceof AnnotatedParameterizedType parameterized) {
            checkElements(parameterized.getAnnotatedActualTypeArguments(), value, path, problems);
        }
    }

    private static void checkElements(AnnotatedType[] arguments, Object value, String path,
                                      List<String> problems) {
        if (value instanceof Collection<?> collection && arguments.length == 1) {
            int i = 0;
            for (Object element : collection) {
                check(arguments[0], element, path + "[" + i++ + "]", problems);
            }
        } else if (value instanceof Map<?, ?> map && arguments.length == 2) {
            map.forEach((key, element) -> {
                check(arguments[0], key, path + " key", problems);
                check(arguments[1], element, path + "[" + key + "]", problems);
            });
        }
    }

    private static Object read(Field field, Object target) {
        try {
            field.setAccessible(true);
            return field.get(target);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot read " + field, e);
        }
    }
}
