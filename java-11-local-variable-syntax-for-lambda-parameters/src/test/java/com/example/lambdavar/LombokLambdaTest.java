package com.example.lambdavar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.function.Function;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class LombokLambdaTest {

    static Class<?> snippet;

    @BeforeAll
    static void compileWithLombok() throws Exception {
        snippet = Javac.loadWithLombok("""
                public static final Function<String, String> LAMBDA =
                        (@lombok.NonNull var name) -> "Hello " + name;

                public static String greet(@lombok.NonNull String name) {
                    return "Hello " + name;
                }

                public static final Function<String, String> METHOD_REF = Snippet::greet;
                """);
    }

    @Test
    void lombokAddsNoCheckInsideALambda() throws Exception {
        assertEquals("Hello null", function("LAMBDA").apply(null));
    }

    @Test
    void lombokChecksAMethodUsedAsAMethodReference() throws Exception {
        var error = assertThrows(NullPointerException.class, () -> function("METHOD_REF").apply(null));
        assertEquals("name is marked non-null but is null", error.getMessage());
    }

    @SuppressWarnings("unchecked")
    private static Function<String, String> function(String field) throws Exception {
        return (Function<String, String>) snippet.getField(field).get(null);
    }
}
