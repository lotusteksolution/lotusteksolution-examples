package com.example.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.orders.Order.Status;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class OrderReportsTest {

    private final List<Order> orders = Order.samples();

    @Test
    void filterBeforeGroupingLosesBob() {
        assertEquals("{Ann=2, Cid=1}", OrderReports.paidCountBroken(orders).toString());
    }

    @Test
    void filteringInsideGroupingKeepsBob() {
        assertEquals("{Ann=2, Bob=0, Cid=1}", OrderReports.paidCount(orders).toString());
        assertEquals(OrderReports.paidCount(orders), OrderReports.paidCountJava8(orders));
        assertEquals("{Ann=50.00, Bob=0, Cid=12.50}", OrderReports.paidTotal(orders).toString());
    }

    @Test
    void toMapThrowsOnDuplicateKeyUnlessYouMerge() {
        var error = assertThrows(IllegalStateException.class,
                () -> OrderReports.spentBroken(orders));
        assertEquals("Duplicate key Ann (attempted merging values 30.00 and 20.00)",
                error.getMessage());

        assertEquals("{Ann=50.00, Bob=59.90, Cid=12.50}", OrderReports.spent(orders).toString());
    }

    @Test
    void toMapThrowsOnNullValueEvenWithMergeFunction() {
        assertThrows(NullPointerException.class, () -> OrderReports.couponsBroken(orders));

        Map<Integer, String> coupons = OrderReports.coupons(orders);
        assertEquals("{1=null, 2=null, 3=SPRING, 4=null}", coupons.toString());
    }

    @Test
    void nullableMapWorksInParallelAndStillRejectsDuplicates() {
        Map<Integer, String> result = IntStream.range(0, 1_000).boxed().parallel()
                .collect(MoreCollectors.toNullableMap(i -> i, i -> i % 2 == 0 ? "even" : null));
        assertEquals(1_000, result.size());
        assertNull(result.get(1));
        assertEquals(IntStream.range(0, 1_000).boxed().toList(), new ArrayList<>(result.keySet()));

        assertThrows(IllegalStateException.class, () -> Stream.of("a", "a")
                .collect(MoreCollectors.toNullableMap(s -> s, s -> null)));
    }

    @Test
    void groupingByRejectsNullKey() {
        var noCustomer = List.of(new Order(9, null, Status.PAID, BigDecimal.ONE, null));
        var error = assertThrows(NullPointerException.class,
                () -> OrderReports.byCustomer(noCustomer));
        assertEquals("element cannot be mapped to a null key", error.getMessage());
    }

    @Test
    void partitioningAlwaysHasBothKeysButGroupingDoesNot() {
        assertEquals("{false=[2], true=[1, 3, 4]}", OrderReports.idsByPaid(orders).toString());
        assertEquals("{false=[], true=[]}", OrderReports.idsByPaid(List.of()).toString());

        Map<Boolean, List<Order>> grouped = Stream.<Order>empty()
                .collect(Collectors.groupingBy(Order::isPaid));
        assertNull(grouped.get(true));
    }

    @Test
    void onlyCollectorsToListCanBeChangedLater() {
        List<String> mutable = Stream.of("a").collect(Collectors.toList());
        mutable.add("b");
        assertEquals(List.of("a", "b"), mutable);

        List<String> fixed = Stream.of("a").toList();
        assertThrows(UnsupportedOperationException.class, () -> fixed.add("b"));

        assertEquals(Arrays.asList("a", null), Stream.of("a", null).toList());
        assertThrows(NullPointerException.class,
                () -> Stream.of("a", null).collect(Collectors.toUnmodifiableList()));
    }

    @Test
    void theEverydayCollectors() {
        assertEquals(List.of(1, 2, 3, 4), OrderReports.ids(orders));
        assertEquals(Set.of("Ann", "Bob", "Cid"), OrderReports.customers(orders));
        assertEquals("[Ann, Bob, Cid]", OrderReports.customerLine(orders));
        assertEquals("Ann", OrderReports.byId(orders).get(3).customer());
        assertEquals("{Ann=[3, 4], Bob=[2], Cid=[1]}",
                OrderReports.idsByCustomer(orders).toString());
        assertEquals(2, OrderReports.byCustomer(orders).get("Ann").size());

        var stats = OrderReports.nameLengths(orders);
        assertEquals(4, stats.getCount());
        assertEquals(12, stats.getSum());
        assertEquals(3.0, stats.getAverage());

        assertEquals(new OrderReports.Summary(4, new BigDecimal("122.40")),
                OrderReports.summary(orders));
    }

    @Test
    void emptyStreamGivesMisleadingStatistics() {
        var stats = OrderReports.nameLengths(List.of());
        assertEquals(0, stats.getCount());
        assertEquals(Integer.MAX_VALUE, stats.getMin());
        assertFalse(stats.getAverage() > 0);
        assertTrue(OrderReports.byCustomer(List.of()).isEmpty());
    }
}
