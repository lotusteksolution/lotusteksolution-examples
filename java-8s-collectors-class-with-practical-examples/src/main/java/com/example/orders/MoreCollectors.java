package com.example.orders;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collector;

public final class MoreCollectors {

    private MoreCollectors() {
    }

    /** Like toMap, but keeps null values and the order of the stream. */
    public static <T, K, V> Collector<T, ?, Map<K, V>> toNullableMap(
            Function<? super T, ? extends K> key,
            Function<? super T, ? extends V> value) {
        return Collector.of(
                LinkedHashMap::new,
                (map, item) -> putOnce(map, key.apply(item), value.apply(item)),
                (left, right) -> {
                    right.forEach((k, v) -> putOnce(left, k, v));
                    return left;
                });
    }

    private static <K, V> void putOnce(Map<K, V> map, K key, V value) {
        if (map.containsKey(key)) {
            throw new IllegalStateException("Duplicate key " + key);
        }
        map.put(key, value);
    }
}
