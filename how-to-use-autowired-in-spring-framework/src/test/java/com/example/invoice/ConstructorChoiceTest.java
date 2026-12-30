package com.example.invoice;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.stereotype.Component;

class ConstructorChoiceTest {

    @Component
    static class TwoConstructors {

        TwoConstructors(TaxRates taxRates) {
        }

        TwoConstructors(TaxRates taxRates, String label) {
        }
    }

    @Component
    static class WithNoArgConstructor {

        private TaxRates taxRates;

        WithNoArgConstructor() {
        }

        WithNoArgConstructor(TaxRates taxRates) {
            this.taxRates = taxRates;
        }
    }

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withBean(TaxRates.class);

    @Test
    void twoConstructorsWithoutAutowiredFail() {
        runner.withUserConfiguration(TwoConstructors.class).run(context ->
                assertThat(context).getFailure().rootCause()
                        .isInstanceOf(NoSuchMethodException.class));
    }

    @Test
    void noArgConstructorWinsSilently() {
        runner.withUserConfiguration(WithNoArgConstructor.class).run(context ->
                assertThat(context.getBean(WithNoArgConstructor.class).taxRates).isNull());
    }
}
