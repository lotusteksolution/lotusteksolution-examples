package com.example.traps;

import com.example.payments.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.NoUniqueBeanDefinitionException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Fallback;
import org.springframework.context.annotation.Primary;

import static org.assertj.core.api.Assertions.assertThat;

class WhichBeanWinsTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner();

    // No annotation at the injection point: only the parameter name says "card".
    record RefundService(PaymentService cardPayments) {
    }

    record PlainService(PaymentService paymentService) {
    }

    record QualifiedService(@Qualifier("cardPayments") PaymentService paymentService) {
    }

    record TypoService(@Qualifier("cardPayment") PaymentService paymentService) {
    }

    @Configuration
    static class NoDefault {
        @Bean PaymentService cardPayments() { return amount -> "card"; }
        @Bean PaymentService payPalPayments() { return amount -> "paypal"; }
    }

    @Configuration
    static class PayPalIsPrimary {
        @Bean PaymentService cardPayments() { return amount -> "card"; }
        @Bean @Primary PaymentService payPalPayments() { return amount -> "paypal"; }
    }

    @Configuration
    static class TwoPrimaries {
        @Bean @Primary PaymentService cardPayments() { return amount -> "card"; }
        @Bean @Primary PaymentService payPalPayments() { return amount -> "paypal"; }
    }

    @Configuration
    static class SandboxIsFallback {
        @Bean @Fallback PaymentService sandboxPayments() { return amount -> "sandbox"; }
    }

    @Configuration
    static class RealPayments {
        @Bean PaymentService cardPayments() { return amount -> "card"; }
    }

    @Configuration
    static class CardOnlyOnRequest {
        @Bean(defaultCandidate = false) PaymentService cardPayments() { return amount -> "card"; }
        @Bean PaymentService payPalPayments() { return amount -> "paypal"; }
    }

    @Test
    void parameterNamePicksTheBeanWhenThereIsNoPrimary() {
        runner.withUserConfiguration(NoDefault.class, RefundService.class).run(context ->
                assertThat(context.getBean(RefundService.class).cardPayments().processPayment(null))
                        .isEqualTo("card"));
    }

    @Test
    void addingPrimarySilentlyBeatsTheParameterName() {
        runner.withUserConfiguration(PayPalIsPrimary.class, RefundService.class).run(context ->
                assertThat(context.getBean(RefundService.class).cardPayments().processPayment(null))
                        .isEqualTo("paypal"));
    }

    @Test
    void qualifierStillBeatsPrimary() {
        runner.withUserConfiguration(PayPalIsPrimary.class, QualifiedService.class).run(context ->
                assertThat(context.getBean(QualifiedService.class).paymentService().processPayment(null))
                        .isEqualTo("card"));
    }

    @Test
    void twoPrimariesFail() {
        runner.withUserConfiguration(TwoPrimaries.class, PlainService.class).run(context ->
                assertThat(context).getFailure()
                        .hasRootCauseInstanceOf(NoUniqueBeanDefinitionException.class)
                        .rootCause().hasMessageContaining("more than one 'primary' bean found"));
    }

    @Test
    void typoInQualifierFailsInsteadOfUsingPrimary() {
        runner.withUserConfiguration(PayPalIsPrimary.class, TypoService.class).run(context ->
                assertThat(context).hasFailed());
    }

    @Test
    void fallbackIsUsedOnlyWhenItIsAlone() {
        runner.withUserConfiguration(SandboxIsFallback.class, PlainService.class).run(context ->
                assertThat(context.getBean(PlainService.class).paymentService().processPayment(null))
                        .isEqualTo("sandbox"));
        runner.withUserConfiguration(SandboxIsFallback.class, RealPayments.class, PlainService.class).run(context ->
                assertThat(context.getBean(PlainService.class).paymentService().processPayment(null))
                        .isEqualTo("card"));
    }

    @Test
    void nonDefaultCandidateNeedsAQualifier() {
        runner.withUserConfiguration(CardOnlyOnRequest.class, PlainService.class, QualifiedService.class)
                .run(context -> {
                    assertThat(context.getBean(PlainService.class).paymentService().processPayment(null))
                            .isEqualTo("paypal");
                    assertThat(context.getBean(QualifiedService.class).paymentService().processPayment(null))
                            .isEqualTo("card");
                });
    }
}
