package com.example.orders;

import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.filtering;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.partitioningBy;
import static java.util.stream.Collectors.reducing;
import static java.util.stream.Collectors.summarizingInt;
import static java.util.stream.Collectors.teeing;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;
import static java.util.stream.Collectors.toSet;

import java.math.BigDecimal;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;

public final class OrderReports {

    private OrderReports() {
    }

    // --- Lists, sets and strings ---

    public static List<Integer> ids(List<Order> orders) {
        return orders.stream().map(Order::id).collect(toList());
    }

    public static Set<String> customers(List<Order> orders) {
        return orders.stream().map(Order::customer).collect(toSet());
    }

    public static String customerLine(List<Order> orders) {
        return orders.stream()
                .map(Order::customer)
                .distinct()
                .sorted()
                .collect(joining(", ", "[", "]"));
    }

    // --- Maps ---

    public static Map<Integer, Order> byId(List<Order> orders) {
        return orders.stream().collect(toMap(Order::id, Function.identity()));
    }

    /** Throws IllegalStateException as soon as one customer has two orders. */
    public static Map<String, BigDecimal> spentBroken(List<Order> orders) {
        return orders.stream().collect(toMap(Order::customer, Order::total));
    }

    public static Map<String, BigDecimal> spent(List<Order> orders) {
        return orders.stream()
                .collect(toMap(Order::customer, Order::total, BigDecimal::add, TreeMap::new));
    }

    // --- Groups ---

    public static Map<String, List<Order>> byCustomer(List<Order> orders) {
        return orders.stream().collect(groupingBy(Order::customer));
    }

    public static Map<String, List<Integer>> idsByCustomer(List<Order> orders) {
        return orders.stream()
                .collect(groupingBy(Order::customer, TreeMap::new, mapping(Order::id, toList())));
    }

    /** Customers without a paid order vanish from the result. */
    public static Map<String, Long> paidCountBroken(List<Order> orders) {
        return orders.stream()
                .filter(Order::isPaid)
                .collect(groupingBy(Order::customer, TreeMap::new, counting()));
    }

    /** Every customer stays, with 0 when nothing was paid. Java 9+. */
    public static Map<String, Long> paidCount(List<Order> orders) {
        return orders.stream()
                .collect(groupingBy(Order::customer, TreeMap::new,
                        filtering(Order::isPaid, counting())));
    }

    /** Same result as paidCount, using only what Java 8 has. */
    public static Map<String, Long> paidCountJava8(List<Order> orders) {
        return orders.stream()
                .collect(groupingBy(Order::customer, TreeMap::new,
                        collectingAndThen(toList(),
                                group -> group.stream().filter(Order::isPaid).count())));
    }

    public static Map<Boolean, List<Integer>> idsByPaid(List<Order> orders) {
        return orders.stream()
                .collect(partitioningBy(Order::isPaid, mapping(Order::id, toList())));
    }

    // --- Numbers ---

    public static IntSummaryStatistics nameLengths(List<Order> orders) {
        return orders.stream().collect(summarizingInt(order -> order.customer().length()));
    }

    public static Map<String, BigDecimal> paidTotal(List<Order> orders) {
        return orders.stream()
                .collect(groupingBy(Order::customer, TreeMap::new,
                        filtering(Order::isPaid,
                                reducing(BigDecimal.ZERO, Order::total, BigDecimal::add))));
    }

    public record Summary(long count, BigDecimal total) {
    }

    /** Two collectors, one pass over the stream. Java 12+. */
    public static Summary summary(List<Order> orders) {
        return orders.stream()
                .collect(teeing(
                        counting(),
                        reducing(BigDecimal.ZERO, Order::total, BigDecimal::add),
                        Summary::new));
    }

    // --- Null values ---

    /** The merge function does not help: a null coupon still throws. */
    public static Map<Integer, String> couponsBroken(List<Order> orders) {
        return orders.stream()
                .collect(toMap(Order::id, Order::coupon, (first, second) -> first));
    }

    public static Map<Integer, String> coupons(List<Order> orders) {
        return orders.stream()
                .collect(MoreCollectors.toNullableMap(Order::id, Order::coupon));
    }
}
