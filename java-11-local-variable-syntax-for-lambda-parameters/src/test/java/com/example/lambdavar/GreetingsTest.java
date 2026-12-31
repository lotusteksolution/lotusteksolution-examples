package com.example.lambdavar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class GreetingsTest {

    @Test
    void nonNullOnALambdaParameterDoesNotStopNull() {
        assertEquals("Hello null", Greetings.LABEL_ONLY.apply(null));
    }

    @Test
    void requireNonNullStopsNullAndNamesIt() {
        var error = assertThrows(NullPointerException.class, () -> Greetings.CHECKED.apply(null));
        assertEquals("name", error.getMessage());
        assertEquals("Hello Ann", Greetings.CHECKED.apply("Ann"));
    }

    @Test
    void filterKeepsNullAwayFromTheLambda() {
        assertEquals(List.of("Hello Ann", "Hello Bob"),
                Greetings.greetAll(Arrays.asList("Ann", null, "Bob")));
    }

    @Test
    void explicitTypeMakesReversedCompile() {
        assertEquals(List.of("Charlie", "Alice", "Bob"),
                Greetings.longestFirst(List.of("Bob", "Charlie", "Alice")));
    }
}
