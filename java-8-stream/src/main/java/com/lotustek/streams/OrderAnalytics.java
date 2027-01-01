package com.lotustek.streams;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Gatherers;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class OrderAnalytics {

    // 1. Creating streams from collections, arrays, primitives, nullable values, and files
    public List<String> normalizeCouponCodes(String[] rawCodes, String bonusCode) {
        Stream<String> baseCodes = Arrays.stream(rawCodes);
        Stream<String> optionalBonus = Stream.ofNullable(bonusCode);

        return Stream.concat(baseCodes, optionalBonus)
                .map(String::trim)
                .filter(code -> !code.isEmpty())
                .map(String::toUpperCase)
                .distinct()
                .toList();
    }

    public List<String> generateInvoiceIds(int startInclusive, int count) {
        return IntStream.range(startInclusive, startInclusive + count)
                .mapToObj(n -> "INV-" + n)
                .toList();
    }

    public List<String> readNonEmptyLines(Path file) throws IOException {
        try (Stream<String> lines = Files.lines(file)) {
            return lines
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .toList();
        }
    }

    // 2. Filtering, mapping, and sorting in one readable pipeline
    public List<String> paidOrderIdsSortedByTotalDesc(List<Order> orders) {
        return orders.stream()
                .filter(order -> order.status() == OrderStatus.PAID)
                .sorted(Comparator.comparingInt(Order::totalCents).reversed())
                .map(Order::id)
                .toList();
    }

    // 3. Flattening nested collections with flatMap
    public Set<String> purchasedCategories(List<Order> orders) {
        return orders.stream()
                .filter(order -> order.status() == OrderStatus.PAID)
                .flatMap(order -> order.items().stream())
                .map(OrderItem::category)
                .collect(Collectors.toSet());
    }

    // 4. Avoiding boxing overhead with primitive IntStream
    public int totalPaidRevenueCents(List<Order> orders) {
        return orders.stream()
                .filter(order -> order.status() == OrderStatus.PAID)
                .mapToInt(Order::totalCents)
                .sum();
    }

    public IntSummaryStatistics paidOrderStats(List<Order> orders) {
        return orders.stream()
                .filter(order -> order.status() == OrderStatus.PAID)
                .mapToInt(Order::totalCents)
                .summaryStatistics();
    }

    // 5. Reducing to a single value or grouping with Collectors
    public Optional<Order> highestValuePaidOrder(List<Order> orders) {
        return orders.stream()
                .filter(order -> order.status() == OrderStatus.PAID)
                .reduce((left, right) -> left.totalCents() >= right.totalCents() ? left : right);
    }

    public Map<OrderStatus, Long> countOrdersByStatus(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(Order::status, Collectors.counting()));
    }

    // 6. Modern Stream additions: takeWhile (Java 9) and Gatherers.windowFixed (Java 24+)
    public List<Order> takeOrdersUnderBudget(List<Order> sortedAscendingOrders, int maxOrderCents) {
        return sortedAscendingOrders.stream()
                .takeWhile(order -> order.totalCents() <= maxOrderCents)
                .toList();
    }

    public List<List<String>> batchPaidOrderIds(List<Order> orders, int batchSize) {
        return orders.stream()
                .filter(order -> order.status() == OrderStatus.PAID)
                .map(Order::id)
                .gather(Gatherers.windowFixed(batchSize))
                .toList();
    }

    // 7. Parallel stream: safe reduction with primitive stream (no shared mutable state)
    public long sumParallelRange(int endInclusive) {
        return IntStream.rangeClosed(1, endInclusive)
                .parallel()
                .asLongStream()
                .sum();
    }
}
