package com.lotusteksolution.lambdas;

import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;

public class LambdaSyntax {

    // No parameters: empty parentheses are required
    static final Supplier<String> GREETING = () -> "hello";

    // One parameter: parentheses are optional
    static final Function<String, Integer> LENGTH = text -> text.length();

    // Two parameters: parentheses are required
    static final BinaryOperator<Integer> SUM = (a, b) -> a + b;

    // Explicit types: declare all parameters or none
    static final BinaryOperator<Integer> PRODUCT = (Integer a, Integer b) -> a * b;

    // Block body: braces, semicolons, and an explicit return
    static final BinaryOperator<Integer> LARGER_DOUBLED = (a, b) -> {
        int larger = Math.max(a, b);
        return larger * 2;
    };

    // Java 11+: var allows annotations on inferred parameters
    static final BinaryOperator<Integer> DIFFERENCE = (var a, var b) -> a - b;

    // Java 22+: unnamed parameter (_) documents an intentionally unused argument
    static final BiFunction<String, Integer, String> UPPERCASE_ONLY = (name, _) -> name.toUpperCase();
}
