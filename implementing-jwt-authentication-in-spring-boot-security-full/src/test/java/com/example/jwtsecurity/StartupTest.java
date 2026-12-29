package com.example.jwtsecurity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.core.NestedExceptionUtils;

/** A bad signing secret must stop the application at startup, not at the first login. */
class StartupTest {

    @Test
    void shortSecretStopsTheApplication() {
        String base64OfMysecret = "--jwt.secret=bXlzZWNyZXQ=";

        assertTrue(startupError(base64OfMysecret).contains("The secret length must be at least 256 bits"));
    }

    @Test
    void unresolvedSecretStopsTheApplication() {
        // What Spring sees when the JWT_SECRET environment variable is not set
        assertEquals("Illegal base64 character 24", startupError("--jwt.secret=${NOT_SET_ANYWHERE}"));
    }

    private static String startupError(String... args) {
        Exception error = assertThrows(Exception.class, () ->
                new SpringApplicationBuilder(JwtSecurityApplication.class)
                        .properties("server.port=0")
                        .run(args)
                        .close());
        return NestedExceptionUtils.getMostSpecificCause(error).getMessage();
    }
}
