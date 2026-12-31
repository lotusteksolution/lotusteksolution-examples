package com.example.chunks;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Gatherers;

public final class Chunks {

    private Chunks() {
    }

    /** Java 24+: independent, unmodifiable chunks. */
    public static <T> List<List<T>> chunk(List<T> list, int size) {
        return list.stream()
                .gather(Gatherers.windowFixed(size))
                .toList();
    }

    /** Any Java version from 8 up: independent chunks, no dependency. */
    public static <T> List<List<T>> chunkCopies(List<T> list, int size) {
        requirePositive(size);
        List<List<T>> chunks = new ArrayList<>();
        for (int from = 0; from < list.size(); from += size) {
            int to = Math.min(from + size, list.size());
            chunks.add(new ArrayList<>(list.subList(from, to)));
        }
        return chunks;
    }

    /** No copying: every chunk is a window onto the original list. */
    public static <T> List<List<T>> chunkViews(List<T> list, int size) {
        requirePositive(size);
        List<List<T>> chunks = new ArrayList<>();
        for (int from = 0; from < list.size(); from += size) {
            int to = Math.min(from + size, list.size());
            chunks.add(list.subList(from, to));
        }
        return chunks;
    }

    /** Fixed number of parts; their sizes differ by at most one. */
    public static <T> List<List<T>> splitInto(List<T> list, int parts) {
        requirePositive(parts);
        List<List<T>> result = new ArrayList<>();
        for (int i = 0; i < parts; i++) {
            int from = (int) ((long) i * list.size() / parts);
            int to = (int) ((i + 1L) * list.size() / parts);
            result.add(new ArrayList<>(list.subList(from, to)));
        }
        return result;
    }

    private static void requirePositive(int value) {
        if (value < 1) {
            throw new IllegalArgumentException("must be at least 1, was " + value);
        }
    }
}
