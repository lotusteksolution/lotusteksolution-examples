package com.example.cycle;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.BeanCurrentlyInCreationException;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;

@ExtendWith(OutputCaptureExtension.class)
class CircularDependencyTest {

    private static final String ALLOW = "--spring.main.allow-circular-references=true";

    private static ConfigurableApplicationContext start(Class<?>[] beans, String... args) {
        return new SpringApplicationBuilder(beans).web(WebApplicationType.NONE).run(args);
    }

    private static Class<?>[] beans(Class<?>... beans) {
        return beans;
    }

    @Test
    void constructorCycleStopsStartup(CapturedOutput output) {
        var beans = beans(ConstructorCycle.OrderService.class, ConstructorCycle.LoyaltyService.class);

        assertThatThrownBy(() -> start(beans)).hasRootCauseInstanceOf(BeanCurrentlyInCreationException.class);
        assertThat(output).contains("form a cycle");
    }

    @Test
    void fieldCycleStopsStartupToo(CapturedOutput output) {
        var beans = beans(FieldCycle.OrderService.class, FieldCycle.LoyaltyService.class);

        assertThatThrownBy(() -> start(beans)).hasRootCauseInstanceOf(BeanCurrentlyInCreationException.class);
        assertThat(output).contains("form a cycle");
    }

    @Test
    void theFlagHelpsFieldsButNotConstructors() {
        var fields = beans(FieldCycle.OrderService.class, FieldCycle.LoyaltyService.class);
        try (var context = start(fields, ALLOW)) {
            assertThat(context.getBean(FieldCycle.OrderService.class).loyalty).isNotNull();
        }

        var constructors = beans(ConstructorCycle.OrderService.class, ConstructorCycle.LoyaltyService.class);
        assertThatThrownBy(() -> start(constructors, ALLOW))
                .hasRootCauseInstanceOf(BeanCurrentlyInCreationException.class);
    }

    @Test
    void withMixedInjectionTheFlagWorksInOneOrderOnly() {
        var loyaltyFirst = beans(MixedCycle.LoyaltyService.class, MixedCycle.OrderService.class);
        try (var context = start(loyaltyFirst, ALLOW)) {
            assertThat(context.getBean(MixedCycle.OrderService.class).loyalty).isNotNull();
        }

        var orderFirst = beans(MixedCycle.OrderService.class, MixedCycle.LoyaltyService.class);
        assertThatThrownBy(() -> start(orderFirst, ALLOW))
                .hasRootCauseInstanceOf(BeanCurrentlyInCreationException.class);
    }

    @Test
    void lazyBreaksTheCycle() {
        var beans = beans(LazyCycle.OrderService.class, LazyCycle.LoyaltyService.class);

        try (var context = start(beans)) {
            BigDecimal price = context.getBean(LazyCycle.OrderService.class).place("ann", new BigDecimal("100"));
            assertThat(price).isEqualByComparingTo("90");
        }
    }

    @Test
    void lazyOnTheClassDoesNotBreakTheCycle() {
        var beans = beans(LazyClassCycle.OrderService.class, LazyClassCycle.LoyaltyService.class);

        assertThatThrownBy(() -> start(beans)).hasRootCauseInstanceOf(BeanCurrentlyInCreationException.class);
    }

    @Test
    void mixedInjectionStopsStartupWithoutTheFlag() {
        var beans = beans(MixedCycle.LoyaltyService.class, MixedCycle.OrderService.class);

        assertThatThrownBy(() -> start(beans)).hasRootCauseInstanceOf(BeanCurrentlyInCreationException.class);
    }

    @Test
    void lazyHidesAMissingBeanUntilTheFirstCall() {
        try (var context = start(beans(LazyCycle.LoyaltyService.class))) {
            var loyalty = context.getBean(LazyCycle.LoyaltyService.class);

            assertThatThrownBy(() -> loyalty.priceFor("ann", new BigDecimal("100")))
                    .isInstanceOf(NoSuchBeanDefinitionException.class);
        }
    }
}
