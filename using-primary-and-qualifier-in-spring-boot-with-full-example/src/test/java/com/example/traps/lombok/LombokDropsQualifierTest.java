package com.example.traps.lombok;

import java.math.BigDecimal;

import com.example.payments.CreditCardPaymentService;
import com.example.payments.PayPalPaymentService;
import com.example.payments.PaymentService;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class LombokDropsQualifierTest {

    @RequiredArgsConstructor
    static class BrokenInvoiceService {

        @Qualifier("creditCardPaymentService")
        private final PaymentService paymentService;
    }

    @Test
    void withoutLombokConfigTheQualifierIsIgnored() {
        new ApplicationContextRunner()
                .withUserConfiguration(PayPalPaymentService.class, CreditCardPaymentService.class,
                        BrokenInvoiceService.class)
                .run(context -> {
                    PaymentService injected = context.getBean(BrokenInvoiceService.class).paymentService;
                    assertThat(injected.processPayment(BigDecimal.TEN)).isEqualTo("PayPal payment of $10");
                });
    }
}
