package com.example.payments;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

@SpringBootTest
class PaymentApplicationTest {

    private static final BigDecimal TEN = new BigDecimal("10.00");

    @Autowired CheckoutService checkout;
    @Autowired SubscriptionService subscriptions;
    @Autowired DepositService deposits;
    @Autowired InvoiceService invoices;
    @Autowired PaymentRouter router;

    @Test
    void primaryIsUsedWhenNothingElseIsAsked() {
        assertThat(checkout.checkout(TEN)).isEqualTo("PayPal payment of $10.00");
    }

    @Test
    void qualifierBeatsPrimary() {
        assertThat(subscriptions.renew(TEN)).isEqualTo("Credit card payment of $10.00");
    }

    @Test
    void customQualifierBeatsPrimary() {
        assertThat(deposits.holdDeposit(TEN)).isEqualTo("Credit card payment of $10.00");
    }

    @Test
    void lombokConstructorKeepsTheQualifier() {
        assertThat(invoices.payInvoice(TEN)).isEqualTo("Credit card payment of $10.00");
    }

    @Test
    void mapHoldsEveryImplementationByBeanName() {
        assertThat(router.pay("creditCard", TEN)).isEqualTo("Credit card payment of $10.00");
        assertThat(router.pay("payPal", TEN)).isEqualTo("PayPal payment of $10.00");
        assertThatIllegalArgumentException().isThrownBy(() -> router.pay("cash", TEN));
    }
}
