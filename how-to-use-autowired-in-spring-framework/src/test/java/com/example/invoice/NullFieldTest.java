package com.example.invoice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

/** Four ways to end up with a null dependency. */
@ExtendWith(OutputCaptureExtension.class)
class NullFieldTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withBean(TaxRates.class);

    // --- Cause 1: the object was created with new ---

    @Service
    static class FieldInvoiceService {

        @Autowired
        private TaxRates taxRates;

        BigDecimal taxOn(BigDecimal net, String country) {
            return net.multiply(taxRates.rateFor(country));
        }
    }

    @Test
    void newLeavesTheFieldNull() {
        FieldInvoiceService service = new FieldInvoiceService();

        assertThatNullPointerException()
                .isThrownBy(() -> service.taxOn(new BigDecimal("100"), "DE"))
                .withMessageContaining("\"this.taxRates\" is null");
    }

    @Test
    void springFillsTheSameField() {
        runner.withBean(FieldInvoiceService.class).run(context -> {
            FieldInvoiceService service = context.getBean(FieldInvoiceService.class);
            assertThat(service.taxOn(new BigDecimal("100"), "DE")).isEqualByComparingTo("19");
        });
    }

    // --- Cause 2: the constructor reads the field ---

    @Component
    static class GermanTax {

        @Autowired
        private TaxRates taxRates;

        private final BigDecimal rate;

        GermanTax() {
            this.rate = taxRates.rateFor("DE");
        }
    }

    @Component
    static class FixedGermanTax {

        private final BigDecimal rate;

        FixedGermanTax(TaxRates taxRates) {
            this.rate = taxRates.rateFor("DE");
        }
    }

    @Test
    void constructorRunsBeforeTheFieldIsFilled() {
        runner.withUserConfiguration(GermanTax.class).run(context ->
                assertThat(context).getFailure().hasRootCauseInstanceOf(NullPointerException.class));
    }

    @Test
    void constructorParameterIsReadyInTime() {
        runner.withUserConfiguration(FixedGermanTax.class).run(context ->
                assertThat(context.getBean(FixedGermanTax.class).rate).isEqualByComparingTo("0.19"));
    }

    // --- Cause 3: the field is static ---

    @Component
    static class StaticTax {

        @Autowired
        private static TaxRates taxRates;
    }

    @Test
    void staticFieldIsSkipped(CapturedOutput output) {
        runner.withUserConfiguration(StaticTax.class).run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(StaticTax.taxRates).isNull();
            assertThat(output).contains("Autowired annotation is not supported on static fields");
        });
    }

    // --- Cause 4: a final method on a proxied bean ---

    @Service
    static class ReportService {

        private final TaxRates taxRates;

        ReportService(TaxRates taxRates) {
            this.taxRates = taxRates;
        }

        @Async
        public void emailReport() {
            // slow work here
        }

        public final BigDecimal brokenRate() {
            return taxRates.rateFor("DE");
        }

        public BigDecimal workingRate() {
            return taxRates.rateFor("DE");
        }
    }

    @EnableAsync
    static class AsyncConfig {
    }

    @Test
    void finalMethodOnProxySeesNull() {
        runner.withUserConfiguration(AsyncConfig.class, ReportService.class).run(context -> {
            ReportService service = context.getBean(ReportService.class);

            assertThat(AopUtils.isCglibProxy(service)).isTrue();
            assertThat(service.workingRate()).isEqualByComparingTo("0.19");
            assertThatNullPointerException().isThrownBy(service::brokenRate)
                    .withMessageContaining("\"this.taxRates\" is null");
        });
    }

    @Test
    void sameFinalMethodWorksWithoutProxy() {
        runner.withUserConfiguration(ReportService.class).run(context ->
                assertThat(context.getBean(ReportService.class).brokenRate()).isEqualByComparingTo("0.19"));
    }
}
