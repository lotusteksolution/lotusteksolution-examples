package com.example.shipping;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import java.util.Properties;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RateCatalog {

    private final Properties carriers = load();

    public Optional<RateCalculator> find(String carrier) {
        String className = carriers.getProperty(carrier);
        if (className == null) {
            return Optional.empty();
        }
        try {
            // The name comes from a file, so native-image cannot see which class this is.
            Class<?> type = Class.forName(className, true, Thread.currentThread().getContextClassLoader());
            return Optional.of((RateCalculator) type.getDeclaredConstructor().newInstance());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot create " + className, e);
        }
    }

    private static Properties load() {
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        try (InputStream in = loader.getResourceAsStream("carriers.properties")) {
            if (in == null) {
                throw new IllegalStateException("carriers.properties is not in the application");
            }
            Properties properties = new Properties();
            properties.load(in);
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read carriers.properties", e);
        }
    }
}
