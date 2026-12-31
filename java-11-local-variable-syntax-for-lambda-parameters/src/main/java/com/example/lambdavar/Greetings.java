package com.example.lambdavar;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.jspecify.annotations.NonNull;

public class Greetings {

    // Looks safe. It is not: nothing checks the annotation.
    static final Function<String, String> LABEL_ONLY =
            (@NonNull var name) -> "Hello " + name;

    // A real check: fails right here, and says which value was null.
    static final Function<String, String> CHECKED =
            (@NonNull var name) -> "Hello " + Objects.requireNonNull(name, "name");

    // Or keep nulls away from the lambda in the first place.
    static List<String> greetAll(List<String> names) {
        return names.stream()
                .filter(Objects::nonNull)
                .map(name -> "Hello " + name)
                .collect(Collectors.toList());
    }

    // The compiler needs a real type here: var is not enough.
    static List<String> longestFirst(List<String> names) {
        return names.stream()
                .sorted(Comparator.comparing((String name) -> name.length()).reversed())
                .collect(Collectors.toList());
    }
}
