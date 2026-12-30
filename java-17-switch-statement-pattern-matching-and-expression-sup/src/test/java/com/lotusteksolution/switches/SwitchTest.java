package com.lotusteksolution.switches;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class SwitchTest {

    @Test
    void legacySwitchGivesWrongAnswers() {
        assertEquals("Your order has arrived", LegacyStatusText.describe(OrderStatus.SHIPPED));
        assertEquals("", LegacyStatusText.describe(OrderStatus.CANCELLED));
    }

    @Test
    void switchExpressionFixesBoth() {
        assertEquals("Your order is on its way", StatusText.describe(OrderStatus.SHIPPED));
        assertEquals("Your order was cancelled", StatusText.describe(OrderStatus.CANCELLED));
    }

    @ParameterizedTest
    @EnumSource(OrderStatus.class)
    void everyStatusHasText(OrderStatus status) {
        assertFalse(StatusText.describe(status).isBlank());
    }

    @Test
    void yieldReturnsTheBlockResult() {
        assertEquals(5, StatusText.daysLeft(OrderStatus.PAID, false));
        assertEquals(2, StatusText.daysLeft(OrderStatus.PAID, true));
        assertEquals(0, StatusText.daysLeft(OrderStatus.DELIVERED, false));
    }

    @Test
    void nullSelectorThrows() {
        assertThrows(NullPointerException.class, () -> StatusText.describe(null));
    }

    @Test
    void instanceofPatternsWorkWithoutPreview() {
        assertEquals("String of length 5", TypeNames.describe("hello"));
        assertEquals("Long string starting with abcdefghijklmnopqrst", TypeNames.describe("abcdefghijklmnopqrstuvwxyz"));
        assertEquals("Integer value 123", TypeNames.describe(123));
        assertEquals("Null value", TypeNames.describe(null));
        assertEquals("Unknown type", TypeNames.describe(1.5));
    }

    @Test
    void matchPicksTheRightType() {
        assertEquals("Courier to 1 Main St", DeliveryText.describe(new Delivery.Courier("1 Main St")));
        assertEquals("Collect at Station", DeliveryText.describe(new Delivery.Pickup("Station")));
        assertEquals("Download from /ebook", DeliveryText.describe(new Delivery.Download("/ebook")));
    }
}
