package com.example.traps;

import com.example.payments.PaymentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(OutputCaptureExtension.class)
class StartupErrorTest {

    static class CheckoutService {
        CheckoutService(PaymentService paymentService) {
        }
    }

    @Test
    void twoBeansAndNoHintStopTheApplication(CapturedOutput output) {
        assertThatThrownBy(() -> SpringApplication.run(
                new Class<?>[] {WhichBeanWinsTest.NoDefault.class, CheckoutService.class}, new String[0]))
                .isInstanceOf(Exception.class);

        assertThat(output).contains("required a single bean, but 2 were found:");
    }

    @Test
    void typoInQualifierStopsTheApplication(CapturedOutput output) {
        assertThatThrownBy(() -> SpringApplication.run(
                new Class<?>[] {WhichBeanWinsTest.PayPalIsPrimary.class, WhichBeanWinsTest.TypoService.class},
                new String[0]))
                .isInstanceOf(Exception.class);

        assertThat(output).contains("that could not be found.");
    }
}
