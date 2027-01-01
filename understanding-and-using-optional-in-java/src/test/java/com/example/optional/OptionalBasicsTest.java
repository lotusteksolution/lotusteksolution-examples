package com.example.optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;

class OptionalBasicsTest {

    @Test
    void threeWaysToCreateOne() {
        Optional<String> sure = Optional.of("Hello");
        Optional<String> maybe = Optional.ofNullable(System.getenv("NOT_SET_ANYWHERE"));
        Optional<String> nothing = Optional.empty();

        assertTrue(sure.isPresent());
        assertTrue(maybe.isEmpty());
        assertEquals(nothing, maybe);
        assertThrows(NullPointerException.class, () -> Optional.of(null));
    }

    @Test
    void optionalIntHasNoMapSoTransformTheStreamFirst() {
        OptionalInt longest = IntStream.of(3, 8, 5).max();
        String label = IntStream.of(3, 8, 5).boxed()
                .max(Integer::compare)
                .map(n -> n + " characters")
                .orElse("no words");

        assertEquals(8, longest.orElse(0));
        assertEquals("8 characters", label);
    }

    @Test
    void chainingFromABareNullNeedsATypeHint() {
        assertFalse(compiles("String s = java.util.Optional.ofNullable(null).orElse(\"Default\");"));
        assertTrue(compiles("String s = java.util.Optional.<String>ofNullable(null).orElse(\"Default\");"));
    }

    private static boolean compiles(String field) {
        var source = new SimpleJavaFileObject(URI.create("string:///Snippet.java"), JavaFileObject.Kind.SOURCE) {
            @Override
            public CharSequence getCharContent(boolean ignoreEncodingErrors) {
                return "class Snippet { " + field + " }";
            }
        };
        return ToolProvider.getSystemJavaCompiler()
                .getTask(null, null, new DiagnosticCollector<>(),
                        List.of("-proc:none", "-Xlint:none", "-d", System.getProperty("java.io.tmpdir")),
                        null, List.of(source))
                .call();
    }
}
