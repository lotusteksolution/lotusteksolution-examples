package com.example.payments;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.payments.PaymentMethod.BankTransfer;
import com.example.payments.PaymentMethod.CreditCard;
import com.example.payments.PaymentMethod.PayPal;
import java.math.BigDecimal;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class PaymentFeesTest {

    private final PaymentFees fees = new PaymentFees();

    static Stream<Arguments> payments() {
        return Stream.of(
                Arguments.of(new CreditCard("4242", true), "200.00", "3.00"),
                Arguments.of(new CreditCard("4242", false), "200.00", "5.00"),
                Arguments.of(new PayPal("ana@example.com"), "200.00", "6.30"),
                Arguments.of(new BankTransfer("DE00 TEST"), "999.99", "1.00"),
                Arguments.of(new BankTransfer("DE00 TEST"), "1000.00", "0.00"));
    }

    @ParameterizedTest
    @MethodSource("payments")
    void switchGivesTheSameFeeAsTheOldChain(PaymentMethod method, String amount, String expected) {
        Payment payment = new Payment(method, new BigDecimal(amount));

        assertEquals(new BigDecimal(expected), fees.fee(payment));
        assertEquals(new BigDecimal(expected), new InstanceofFees().fee(payment));
    }

    @Test
    void labelsEachMethod() {
        assertEquals("Card ending in 4242", fees.label(new CreditCard("4242", false)));
        assertEquals("PayPal (ana@example.com)", fees.label(new PayPal("ana@example.com")));
        assertEquals("Bank transfer from DE00 TEST", fees.label(new BankTransfer("DE00 TEST")));
    }

    @Test
    void crash1_nullSelectorThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> fees.label(null));
        assertEquals("Choose a payment method", fees.checkoutLabel(null));
        assertEquals("Card ending in 4242", fees.checkoutLabel(new CreditCard("4242", false)));
    }

    @Test
    void crash2_nullInsideTheRecordThrowsMatchException() {
        UncheckedPayment payment = new UncheckedPayment(null, new BigDecimal("50.00"));

        assertEquals("No payment", fees.uncheckedLabel(null));
        assertThrows(MatchException.class, () -> fees.uncheckedLabel(payment));
    }

    @Test
    void crash2_fixedByRejectingNullInTheConstructor() {
        NullPointerException error = assertThrows(NullPointerException.class,
                () -> new Payment(null, new BigDecimal("50.00")));

        assertEquals("method is required", error.getMessage());
    }
}
