package com.lotusteksolution.functional;

import static com.lotusteksolution.functional.IoFunction.unchecked;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.ToIntFunction;

public class FixedOrders {

    // Fix 1: wrap the checked exception
    static List<String> readNotes(List<Path> files) {
        return files.stream()
                .map(unchecked(Files::readString))
                .toList();
    }

    // Fix 2: let the stream count, don't change a local variable
    static long countPaid(List<Order> orders) {
        return orders.stream()
                .filter(Order::paid)
                .count();
    }

    // Fix 3: different names instead of overloads
    static List<Order> sortByText(List<Order> orders, Function<Order, String> key) {
        return orders.stream().sorted(Comparator.comparing(key)).toList();
    }

    static List<Order> sortByNumber(List<Order> orders, ToIntFunction<Order> key) {
        return orders.stream().sorted(Comparator.comparingInt(key)).toList();
    }
}
