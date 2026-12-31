package com.example.lambdavar;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.function.Function;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;

/** Probes the compiled classes: is the annotation still there after javac is done? */
class ProbeTest {

    static class WithVar {
        static final Function<String, String> F = (@NonNull var s) -> s;
    }

    static class WithType {
        static final Function<String, String> F = (@NonNull String s) -> s;
    }

    @Test
    void annotationOnVarIsNotInTheCompiledClass() {
        assertEquals(0, annotationsOnLambdaParameter(WithVar.class));
        assertEquals(1, annotationsOnLambdaParameter(WithType.class));
    }

    /** javac turns a lambda body into a private method, so reflection can look at it. */
    private static int annotationsOnLambdaParameter(Class<?> type) {
        var lambda = Arrays.stream(type.getDeclaredMethods())
                .filter(m -> m.getName().startsWith("lambda$"))
                .findFirst().orElseThrow();
        return lambda.getAnnotatedParameterTypes()[0].getAnnotations().length;
    }
}
