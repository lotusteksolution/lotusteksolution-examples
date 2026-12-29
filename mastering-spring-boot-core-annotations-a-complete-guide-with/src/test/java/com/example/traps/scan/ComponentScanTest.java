package com.example.traps.scan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.traps.scan.shared.PriceFormatter;
import com.example.traps.scan.shop.Checkout;
import com.example.traps.scan.shop.ShopApplication;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

@ExtendWith(OutputCaptureExtension.class)
class ComponentScanTest {

    @Test
    void siblingPackageIsNotScanned(CapturedOutput output) {
        assertThatThrownBy(() -> app(ShopApplication.class).run());
        assertThat(output).contains("required a bean of type "
                + "'com.example.traps.scan.shared.PriceFormatter' that could not be found");
    }

    @Test
    void mainClassInTheRootPackageFindsBoth() {
        try (var context = app(RootApplication.class).run()) {
            assertThat(context.getBean(Checkout.class)).isNotNull();
            assertThat(context.getBean(PriceFormatter.class)).isNotNull();
        }
    }

    private SpringApplicationBuilder app(Class<?> main) {
        return new SpringApplicationBuilder(main).web(WebApplicationType.NONE);
    }
}
