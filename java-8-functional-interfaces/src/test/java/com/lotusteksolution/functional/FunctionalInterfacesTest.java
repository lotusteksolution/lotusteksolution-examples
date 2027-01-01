package com.lotusteksolution.functional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FunctionalInterfacesTest {

    private final Order shippable = new Order("A-1", new BigDecimal("40.00"), true, false);
    private final Order unpaid = new Order("A-2", new BigDecimal("15.00"), false, false);
    private final Order cancelled = new Order("A-3", new BigDecimal("25.00"), true, true);
    private final List<Order> orders = List.of(shippable, unpaid, cancelled);

    @Test
    void reportUsesAllFiveInterfaces() {
        List<String> printed = new ArrayList<>();

        ShippingReport.print(orders, ShippingReport.READY_TO_SHIP, Order::id, () -> "Nothing to ship", printed::add);
        ShippingReport.print(List.of(unpaid), ShippingReport.READY_TO_SHIP, Order::id, () -> "Nothing to ship", printed::add);

        assertEquals(List.of("A-1", "Nothing to ship"), printed);
        assertEquals(new BigDecimal("80.00"), ShippingReport.combineTotals(orders, BigDecimal::add));
    }

    @Test
    void orderOfDiscountsChangesThePrice() {
        DiscountRule coupon = DiscountRule.amountOff("10.00");
        DiscountRule sale = DiscountRule.percentOff(10);
        BigDecimal price = new BigDecimal("100.00");

        assertEquals(0, new BigDecimal("81").compareTo(coupon.then(sale).apply(price)));
        assertEquals(0, new BigDecimal("80").compareTo(sale.then(coupon).apply(price)));
    }

    @Test
    void andThenRunsLeftToRightAndComposeRunsRightToLeft() {
        Function<Integer, Integer> minusTen = price -> price - 10;
        Function<Integer, Integer> half = price -> price / 2;

        assertEquals(45, minusTen.andThen(half).apply(100));
        assertEquals(40, minusTen.compose(half).apply(100));
    }

    @Test
    void wrappedLambdaReadsFilesAndKeepsTheRealError(@TempDir Path folder) throws Exception {
        Path note = Files.writeString(folder.resolve("note.txt"), "Leave at the door");

        assertEquals(List.of("Leave at the door"), FixedOrders.readNotes(List.of(note)));

        UncheckedIOException error = assertThrows(UncheckedIOException.class,
                () -> FixedOrders.readNotes(List.of(folder.resolve("missing.txt"))));
        assertEquals("java.nio.file.NoSuchFileException", error.getCause().getClass().getName());
    }

    @Test
    void fixedCountAndSortWork() {
        assertEquals(2, FixedOrders.countPaid(orders));
        assertEquals(List.of(shippable, unpaid, cancelled), FixedOrders.sortByText(orders, order -> order.id()));
        assertEquals(List.of(unpaid, cancelled, shippable),
                FixedOrders.sortByNumber(orders, order -> order.total().intValue()));
    }

    @Test
    void orElseDoesTheWorkEvenWhenTheValueExists() {
        List<String> calls = new ArrayList<>();
        Optional<String> saved = Optional.of("saved address");

        saved.orElse(loadDefault(calls));
        assertEquals(1, calls.size());

        saved.orElseGet(() -> loadDefault(calls));
        assertEquals(1, calls.size());
    }

    private String loadDefault(List<String> calls) {
        calls.add("loaded");
        return "default address";
    }

    @Test
    void returnedLambdaDoesNothingUntilYouRunIt() {
        List<String> sent = new ArrayList<>();

        orders.forEach(order -> emailTask(order, sent));
        assertEquals(0, sent.size());

        orders.forEach(order -> emailTask(order, sent).run());
        assertEquals(3, sent.size());
    }

    private Runnable emailTask(Order order, List<String> sent) {
        return () -> sent.add(order.id());
    }
}
