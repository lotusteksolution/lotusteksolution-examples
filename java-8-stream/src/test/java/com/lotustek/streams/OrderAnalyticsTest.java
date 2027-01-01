package com.lotustek.streams;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderAnalyticsTest {

    private final OrderAnalytics analytics = new OrderAnalytics();
    private final StreamPitfalls pitfalls = new StreamPitfalls();

    private final List<Order> sampleOrders = List.of(
            new Order("ORD-101", "ana@example.com", OrderStatus.PAID, List.of(
                    new OrderItem("KB-01", "Hardware", 1, 8900),
                    new OrderItem("CAB-02", "Accessories", 2, 1200)
            )),
            new Order("ORD-102", "ben@example.com", OrderStatus.CANCELLED, List.of(
                    new OrderItem("MON-01", "Hardware", 1, 32000)
            )),
            new Order("ORD-103", "clara@example.com", OrderStatus.PAID, List.of(
                    new OrderItem("BOOK-01", "Books", 3, 2500)
            )),
            new Order("ORD-104", "dan@example.com", OrderStatus.PENDING, List.of(
                    new OrderItem("MOU-01", "Hardware", 1, 4500)
            )),
            new Order("ORD-105", "eva@example.com", OrderStatus.PAID, List.of(
                    new OrderItem("DOCK-01", "Hardware", 1, 14900),
                    new OrderItem("BOOK-02", "Books", 1, 3100)
            )),
            new Order("ORD-106", "finn@example.com", OrderStatus.REFUNDED, List.of(
                    new OrderItem("CAB-03", "Accessories", 1, 1500)
            ))
    );

    @Test
    void createsStreamsFromArraysNullableAndRanges() {
        String[] raw = {" save10 ", "", "WELCOME", "save10"};
        assertEquals(List.of("SAVE10", "WELCOME", "VIP20"),
                analytics.normalizeCouponCodes(raw, " vip20 "));
        assertEquals(List.of("SAVE10", "WELCOME"),
                analytics.normalizeCouponCodes(raw, null));
        assertEquals(List.of("INV-100", "INV-101", "INV-102"),
                analytics.generateInvoiceIds(100, 3));
    }

    @Test
    void readsLinesFromFileAndClosesStream(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("skus.txt");
        Files.writeString(file, "# active skus\n KB-01 \n\nBOOK-01\n");

        assertEquals(List.of("KB-01", "BOOK-01"), analytics.readNonEmptyLines(file));
    }

    @Test
    void lazyIntermediateOperationDoesNotRunWithoutTerminalOperation() {
        AtomicInteger filterCalls = new AtomicInteger();

        Stream<Order> lazyStream = sampleOrders.stream()
                .filter(order -> {
                    filterCalls.incrementAndGet();
                    return order.status() == OrderStatus.PAID;
                });

        // No terminal operation yet: filter has never executed.
        assertEquals(0, filterCalls.get());

        // Short-circuiting terminal operation stops as soon as the first match is found.
        Order firstPaid = lazyStream.findFirst().orElseThrow();
        assertEquals("ORD-101", firstPaid.id());
        assertEquals(1, filterCalls.get());
    }

    @Test
    void filtersSortsMapsFlattensAndSummarizesPaidOrders() {
        assertEquals(List.of("ORD-105", "ORD-101", "ORD-103"),
                analytics.paidOrderIdsSortedByTotalDesc(sampleOrders));

        assertEquals(Set.of("Hardware", "Accessories", "Books"),
                analytics.purchasedCategories(sampleOrders));

        // 11300 + 7500 + 18000 = 36800 cents
        assertEquals(36800, analytics.totalPaidRevenueCents(sampleOrders));

        IntSummaryStatistics stats = analytics.paidOrderStats(sampleOrders);
        assertEquals(3, stats.getCount());
        assertEquals(7500, stats.getMin());
        assertEquals(18000, stats.getMax());
        assertEquals(36800, stats.getSum());

        assertEquals("ORD-105",
                analytics.highestValuePaidOrder(sampleOrders).orElseThrow().id());

        assertEquals(Map.of(
                OrderStatus.PAID, 3L,
                OrderStatus.CANCELLED, 1L,
                OrderStatus.PENDING, 1L,
                OrderStatus.REFUNDED, 1L
        ), analytics.countOrdersByStatus(sampleOrders));
    }

    @Test
    void modernTakeWhileAndGatherersWindowFixed() {
        List<Order> sortedAsc = sampleOrders.stream()
                .sorted(Comparator.comparingInt(Order::totalCents))
                .toList();

        // Totals sorted ascending: 1500, 4500, 7500, 11300, 18000, 32000
        List<String> under10k = analytics.takeOrdersUnderBudget(sortedAsc, 10000).stream()
                .map(Order::id)
                .toList();
        assertEquals(List.of("ORD-106", "ORD-104", "ORD-103"), under10k);

        assertEquals(List.of(List.of("ORD-101", "ORD-103"), List.of("ORD-105")),
                analytics.batchPaidOrderIds(sampleOrders, 2));
    }

    @Test
    void parallelPrimitiveStreamMatchesFormula() {
        assertEquals(500_500L, analytics.sumParallelRange(1000));
    }

    @Test
    void reusingClosedStreamThrowsButSupplierFixWorks() {
        Stream<Order> paid = sampleOrders.stream()
                .filter(order -> order.status() == OrderStatus.PAID);

        assertEquals(3, paid.count());
        assertThrows(IllegalStateException.class, paid::findFirst);

        StreamPitfalls.PaidOrderCounts counts = pitfalls.countPaidOrdersSafely(sampleOrders, 10000);
        assertEquals(3, counts.totalPaid());
        assertEquals(2, counts.highValuePaid());
    }

    @Test
    void streamToListIsUnmodifiableWhileArrayListCollectorIsMutable() {
        List<String> unmodifiable = analytics.paidOrderIdsSortedByTotalDesc(sampleOrders);
        assertThrows(UnsupportedOperationException.class, () -> unmodifiable.add("ORD-999"));

        List<String> mutable = pitfalls.mutablePaidOrderIds(sampleOrders);
        mutable.add("ORD-999");
        assertEquals(4, mutable.size());
    }

    @Test
    void nonIdentitySeedBreaksParallelReduce() {
        List<Integer> amounts = List.of(10, 20, 30, 40, 50, 60, 70, 80);
        int baseFee = 100;

        int correct = pitfalls.correctParallelTotalWithFee(amounts, baseFee);
        int broken = pitfalls.brokenParallelTotalWithFee(amounts, baseFee);

        assertEquals(460, correct);
        assertTrue(broken > correct,
                "Expected parallel reduce with non-identity seed to overcount, got " + broken);
    }

    @Test
    void filteringBeforeSortingDoesFewerComparisons() {
        int sortFirst = pitfalls.comparisonsWhenSortingBeforeFiltering(sampleOrders);
        int filterFirst = pitfalls.comparisonsWhenFilteringBeforeSorting(sampleOrders);

        assertTrue(filterFirst < sortFirst,
                "Expected filter-then-sort (" + filterFirst + ") < sort-then-filter (" + sortFirst + ")");
    }
}
