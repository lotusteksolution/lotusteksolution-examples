package com.lotusteksolution.lambda;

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

    // Explicit types: all parameters or none
    static final BinaryOperator<Integer> PRODUCT = (Integer a, Integer b) -> a * b;

    // Block body: braces, semicolons and an explicit return
    static final BinaryOperator<Integer> LARGER_DOUBLED = (a, b) -> {
        int larger = Math.max(a, b);
        return larger * 2;
    };
}
