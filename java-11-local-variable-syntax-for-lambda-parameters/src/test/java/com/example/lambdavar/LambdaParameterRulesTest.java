package com.example.lambdavar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LambdaParameterRulesTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "BinaryOperator<Integer> add = (x, y) -> x + y;",
            "BinaryOperator<Integer> add = (var x, var y) -> x + y;",
            "BinaryOperator<Integer> add = (Integer x, Integer y) -> x + y;",
            "BinaryOperator<Integer> add = (@NonNull var x, final var y) -> x + y;"
    })
    void compilesOnJava11(String code) throws IOException {
        assertEquals(List.of(), Javac.compile(11, code));
    }

    @Test
    void varNeedsJava11() throws IOException {
        assertError(10, "BinaryOperator<Integer> add = (var x, var y) -> x + y;",
                "var syntax in implicit lambdas are not supported in -source 10");
    }

    @Test
    void everyParameterMustUseTheSameStyle() throws IOException {
        assertError(25, "BinaryOperator<Integer> add = (var x, y) -> x + y;",
                "cannot mix 'var' and implicitly-typed parameters");
        assertError(25, "BinaryOperator<Integer> add = (var x, Integer y) -> x + y;",
                "cannot mix 'var' and explicitly-typed parameters");
    }

    @Test
    void intDoesNotMatchInteger() throws IOException {
        assertError(25, "BinaryOperator<Integer> add = (int x, int y) -> x + y;",
                "incompatible parameter types in lambda expression");
    }

    @Test
    void varNeedsParentheses() throws IOException {
        assertFalse(Javac.compile(25, "Function<String, Integer> size = var s -> s.length();").isEmpty());
    }

    @Test
    void annotationNeedsVarOrAType() throws IOException {
        assertFalse(Javac.compile(25, "Function<String, Integer> size = (@NonNull s) -> s.length();").isEmpty());
        assertEquals(List.of(), Javac.compile(25, "Function<String, Integer> size = (@NonNull var s) -> s.length();"));
    }

    @Test
    void varDoesNotHelpTheCompilerFindTheType() throws IOException {
        assertError(25, "Comparator<String> c = Comparator.comparing((var s) -> s.length()).reversed();",
                "location: variable s of type java.lang.Object");
        assertEquals(List.of(), Javac.compile(25,
                "Comparator<String> c = Comparator.comparing((String s) -> s.length()).reversed();"));
        assertEquals(List.of(), Javac.compile(25,
                "Comparator<String> c = Comparator.comparing(String::length).reversed();"));
    }

    @Test
    void annotatingOneParameterMeansVarOnAll() throws IOException {
        assertError(25, "BinaryOperator<Integer> add = (@NonNull var x, y) -> x + y;", "cannot mix");
        assertEquals(List.of(), Javac.compile(25,
                "BinaryOperator<Integer> add = (@NonNull var x, var y) -> x + y;"));
    }

    @Test
    void underscoreNeedsJava22() throws IOException {
        String code = "BinaryOperator<Integer> second = (_, y) -> y;";
        assertFalse(Javac.compile(17, code).isEmpty());
        assertEquals(List.of(), Javac.compile(22, code));
    }

    private static void assertError(int release, String code, String expected) throws IOException {
        List<String> messages = Javac.compile(release, code);
        assertTrue(messages.stream().anyMatch(m -> m.contains(expected)), () -> "javac said: " + messages);
    }
}
