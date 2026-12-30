package com.example.shipping;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Properties;

import org.junit.jupiter.api.Test;

import io.quarkus.runtime.annotations.RegisterForReflection;

class NativeReadinessTest {

    @Test
    void everyCarrierClassIsRegisteredForReflection() throws Exception {
        Properties carriers = read("carriers.properties");
        assertFalse(carriers.isEmpty());

        for (String carrier : carriers.stringPropertyNames()) {
            Class<?> type = Class.forName(carriers.getProperty(carrier));
            assertTrue(type.isAnnotationPresent(RegisterForReflection.class),
                    type.getName() + " needs @RegisterForReflection or the native build drops it");
        }
    }

    @Test
    void carrierFileIsIncludedInTheNativeExecutable() throws Exception {
        String includes = read("application.properties")
                .getProperty("quarkus.native.resources.includes", "");

        assertTrue(Arrays.asList(includes.split(",")).contains("carriers.properties"),
                "carriers.properties is missing from quarkus.native.resources.includes");
    }

    private static Properties read(String name) throws IOException {
        try (InputStream in = NativeReadinessTest.class.getResourceAsStream("/" + name)) {
            Properties properties = new Properties();
            properties.load(in);
            return properties;
        }
    }
}
