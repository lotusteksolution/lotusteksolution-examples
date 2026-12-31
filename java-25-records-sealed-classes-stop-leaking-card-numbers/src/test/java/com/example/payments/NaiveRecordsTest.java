package com.example.payments;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Shows what goes wrong with plain records, before any fix. */
class NaiveRecordsTest {

    record NaiveCard(String cardNumber, String holderName) {}

    record NaiveOrder(String orderId, List<String> items) {}

    record Price(BigDecimal amount) {}

    @Test
    void generatedToStringPrintsTheFullCardNumber() {
        var card = new NaiveCard("4111111111111111", "John Doe");

        assertEquals("NaiveCard[cardNumber=4111111111111111, holderName=John Doe]",
                card.toString());
    }

    @Test
    void theCallerCanStillChangeTheOrder() {
        var items = new ArrayList<>(List.of("KEYBOARD"));
        var order = new NaiveOrder("ORD-1001", items);

        items.add("LAPTOP");

        assertEquals(List.of("KEYBOARD", "LAPTOP"), order.items());
    }

    @Test
    void equalPricesAreNotEqualRecords() {
        assertNotEquals(new Price(new BigDecimal("10.0")), new Price(new BigDecimal("10.00")));
    }
}
