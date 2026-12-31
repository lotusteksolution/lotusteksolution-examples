package com.lotusteksolution.typeannotations;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Every place a TYPE_USE annotation can go. If this file compiles, the syntax is right. */
public class Placements<T extends @NonNull Object> implements @NonNull Cloneable {

    // Arrays: the annotation belongs to whatever stands right after it
    @NonNull String[] elementsNotNull = {"a"};
    String @NonNull [] arrayNotNull = {"a"};

    // Nested and fully qualified names: right before the last simple name
    Map.@NonNull Entry<String, Integer> entry = Map.entry("a", 1);
    java.time.@NonNull LocalDate date = java.time.LocalDate.EPOCH;

    // Return type and parameter
    @NonNull String greet(@NonNull String name) {
        return "Hello, " + name;
    }

    // Throws clause
    void load() throws @NonNull IOException {
        throw new IOException("disk");
    }

    void insideMethodBodies(Object input) {
        List<@NonNull String> names = new @NonNull ArrayList<>();  // generics and new
        if (input instanceof @NonNull String) {                    // instanceof
            names.add((@NonNull String) input);                    // cast
        }
        Function<String, Integer> length = @NonNull String::length; // method reference
        names.forEach(length::apply);
    }
}
