package com.example.payments;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.payments.PaymentResult.Approved;
import com.example.payments.PaymentResult.Declined;
import com.example.payments.PaymentResult.Pending;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PaymentTest {

    private static final String CARD = "4111111111111111";

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-30T10:00:00Z"), ZoneOffset.UTC);
    private final PaymentProcessor processor = new PaymentProcessor(clock);

    private static Order orderPaidWith(PaymentMethod method) {
        return new Order("ORD-1001",
                List.of(new OrderLine("KEYBOARD", 2, new BigDecimal("74.50"))), method);
    }

    @Test
    void printingAnOrderNeverShowsTheCardNumber() {
        var text = orderPaidWith(new CreditCardPayment(CARD, "John Doe", "12/28")).toString();

        assertFalse(text.contains(CARD));
        assertEquals("Order[orderId=ORD-1001, "
                + "lines=[OrderLine[sku=KEYBOARD, quantity=2, unitPrice=74.50]], "
                + "paymentMethod=CreditCardPayment[number=****1111, holderName=John Doe, "
                + "expiry=2028-12]]", text);
    }

    @Test
    void aRejectedNumberIsNotInTheErrorMessage() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> new SensitiveNumber("4111-1111-1111-1111"));

        assertFalse(error.getMessage().contains("4111"));
    }

    @Test
    void changingTheOriginalListDoesNotChangeTheOrder() {
        var lines = new ArrayList<>(List.of(new OrderLine("KEYBOARD", 1, new BigDecimal("10"))));
        var order = new Order("ORD-1001", lines, new PayPalPayment("customer@example.com"));

        lines.clear();

        assertEquals(1, order.lines().size());
        assertThrows(UnsupportedOperationException.class, () -> order.lines().clear());
    }

    @Test
    void samePriceMeansSameRecord() {
        assertEquals(new OrderLine("KEYBOARD", 1, new BigDecimal("10.0")),
                new OrderLine("KEYBOARD", 1, new BigDecimal("10.00")));
    }

    @Test
    void parsesTheExpiryFromTheForm() {
        assertEquals(YearMonth.of(2028, 12),
                new CreditCardPayment(CARD, "John Doe", "12/28").expiry());
        assertThrows(IllegalArgumentException.class,
                () -> new CreditCardPayment(CARD, "John Doe", "13/28"));
    }

    @Test
    void handlesEveryPaymentMethod() {
        var total = new BigDecimal("149.00");

        assertEquals(new Approved(total, "card ****1111"),
                processor.process(orderPaidWith(new CreditCardPayment(CARD, "John Doe", "12/26"))));
        assertEquals(new Declined("card expired in 2026-11"),
                processor.process(orderPaidWith(new CreditCardPayment(CARD, "John Doe", "11/26"))));
        assertEquals(new Approved(total, "PayPal customer@example.com"),
                processor.process(orderPaidWith(new PayPalPayment("customer@example.com"))));
        assertEquals(new Pending(total, "transfer from ****3000"),
                processor.process(orderPaidWith(new BankTransferPayment(
                        new SensitiveNumber("DE89370400440532013000"), "COBADEFF"))));
    }

    @Test
    void mainPrintsMaskedReceipts() {
        var original = System.out;
        var captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true));
        try {
            MainApp.main(new String[0]);
        } finally {
            System.setOut(original);
        }

        assertEquals("""
                Order[orderId=ORD-1001, lines=[OrderLine[sku=KEYBOARD, quantity=1, unitPrice=149.99]], \
                paymentMethod=CreditCardPayment[number=****1111, holderName=John Doe, expiry=2068-12]]
                Paid 149.99 with card ****1111
                Paid 149.99 with PayPal customer@example.com
                """, captured.toString());
    }
}
