package com.example.optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class OptionalJsonTest {

    record Profile(String email, Optional<String> nickname) {}

    private final Profile alice = new Profile("alice@example.com", Optional.of("Alice"));
    private final Profile carol = new Profile("carol@example.com", Optional.empty());

    @Test
    void jackson2RefusesOptionalWithoutTheJdk8Module() {
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper();

        var error = assertThrows(com.fasterxml.jackson.databind.exc.InvalidDefinitionException.class,
                () -> mapper.writeValueAsString(alice));
        assertTrue(error.getMessage().contains("jackson-datatype-jdk8"), error.getMessage());
    }

    @Test
    void jackson3WritesTheValueOrNull() {
        var mapper = new tools.jackson.databind.ObjectMapper();

        assertEquals("{\"email\":\"alice@example.com\",\"nickname\":\"Alice\"}",
                mapper.writeValueAsString(alice));
        assertEquals("{\"email\":\"carol@example.com\",\"nickname\":null}",
                mapper.writeValueAsString(carol));
    }
}
