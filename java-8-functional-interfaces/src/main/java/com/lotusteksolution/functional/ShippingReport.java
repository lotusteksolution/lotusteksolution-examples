package com.lotusteksolution.functional;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class ShippingReport {

    static final Predicate<Order> PAID = Order::paid;
    static final Predicate<Order> READY_TO_SHIP = PAID.and(Predicate.not(Order::cancelled));

    static void print(List<Order> orders,
                      Predicate<Order> rule,
                      Function<Order, String> label,
                      Supplier<String> whenEmpty,
                      Consumer<String> output) {
        List<String> lines = orders.stream()
                .filter(rule)
                .map(label)
                .toList();

        if (lines.isEmpty()) {
            output.accept(whenEmpty.get());
        } else {
            lines.forEach(output);
        }
    }

    static BigDecimal combineTotals(List<Order> orders, BinaryOperator<BigDecimal> combine) {
        return orders.stream()
                .map(Order::total)
                .reduce(BigDecimal.ZERO, combine);
    }

    public static void main(String[] args) {
        List<Order> orders = List.of(
                new Order("A-1", new BigDecimal("40.00"), true, false),
                new Order("A-2", new BigDecimal("15.00"), false, false),
                new Order("A-3", new BigDecimal("25.00"), true, true));

        print(orders,
                READY_TO_SHIP,
                order -> order.id() + ": " + order.total(),
                () -> "Nothing to ship",
                System.out::println);

        System.out.println("All orders: " + combineTotals(orders, BigDecimal::add));
    }
}
