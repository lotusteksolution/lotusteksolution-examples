package com.lotusteksolution.lambdas;

public class Calculator {

    static final MathOperation OLD_ADDITION = new MathOperation() {
        @Override
        public int operation(int a, int b) {
            return a + b;
        }
    };

    static final MathOperation ADDITION = (a, b) -> a + b;
    static final MathOperation SUBTRACTION = (a, b) -> a - b;

    static int calculate(int a, int b, MathOperation operation) {
        return operation.operation(a, b);
    }
}
