package com.lotustek.streams;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class StreamPitfalls {

    // Pitfall 1: Reusing a stream throws IllegalStateException.
    // Fix: wrap the pipeline setup in a Supplier<Stream<T>> or materialize once.
    public record PaidOrderCounts(long totalPaid, long highValuePaid) {}

    public PaidOrderCounts countPaidOrdersSafely(List<Order> orders, int highValueThresholdCents) {
        Supplier<Stream<Order>> paidOrders = () -> orders.stream()
                .filter(order -> order.status() == OrderStatus.PAID);

        long totalPaid = paidOrders.get().count();
        long highValuePaid = paidOrders.get()
                .filter(order -> order.totalCents() >= highValueThresholdCents)
                .count();

        return new PaidOrderCounts(totalPaid, highValuePaid);
    }

    // Pitfall 2: Stream.toList() returns an unmodifiable list.
    // When callers need to mutate the result, collect into an ArrayList explicitly.
    public List<String> mutablePaidOrderIds(List<Order> orders) {
        return orders.stream()
                .filter(order -> order.status() == OrderStatus.PAID)
                .map(Order::id)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    // Pitfall 3: Non-identity seed in parallel reduce gives the wrong answer.
    // Broken: parallelStream().reduce(baseFeeCents, Integer::sum) adds baseFeeCents to EVERY chunk.
    public int brokenParallelTotalWithFee(List<Integer> amounts, int baseFeeCents) {
        return amounts.parallelStream()
                .reduce(baseFeeCents, Integer::sum);
    }

    // Fix: reduce with the true identity (0), then add the fee once.
    public int correctParallelTotalWithFee(List<Integer> amounts, int baseFeeCents) {
        int sum = amounts.parallelStream()
                .mapToInt(Integer::intValue)
                .sum();
        return baseFeeCents + sum;
    }

    // Pitfall 4: Putting sorted() before filter() sorts elements you are about to throw away.
    public int comparisonsWhenSortingBeforeFiltering(List<Order> orders) {
        AtomicInteger comparisons = new AtomicInteger();
        Comparator<Order> tracked = (a, b) -> {
            comparisons.incrementAndGet();
            return Integer.compare(a.totalCents(), b.totalCents());
        };

        orders.stream()
                .sorted(tracked)
                .filter(order -> order.status() == OrderStatus.PAID)
                .toList();

        return comparisons.get();
    }

    public int comparisonsWhenFilteringBeforeSorting(List<Order> orders) {
        AtomicInteger comparisons = new AtomicInteger();
        Comparator<Order> tracked = (a, b) -> {
            comparisons.incrementAndGet();
            return Integer.compare(a.totalCents(), b.totalCents());
        };

        orders.stream()
                .filter(order -> order.status() == OrderStatus.PAID)
                .sorted(tracked)
                .toList();

        return comparisons.get();
    }
}
