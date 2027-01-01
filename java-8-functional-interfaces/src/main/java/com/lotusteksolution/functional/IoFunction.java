package com.lotusteksolution.functional;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Function;

@FunctionalInterface
public interface IoFunction<T, R> {

    R apply(T input) throws IOException;

    static <T, R> Function<T, R> unchecked(IoFunction<T, R> risky) {
        return input -> {
            try {
                return risky.apply(input);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        };
    }
}
