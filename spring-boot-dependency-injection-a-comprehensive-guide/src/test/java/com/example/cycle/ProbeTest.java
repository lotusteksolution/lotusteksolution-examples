package com.example.cycle;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;

/** Probes what a field cycle does with an @Async bean when the flag is on. */
class ProbeTest {

    @Test
    void asyncBeanInAFieldCycleIsInjectedAsItsProxy() {
        try (var context = new SpringApplicationBuilder(AsyncCycle.AsyncConfig.class,
                AsyncCycle.LoyaltyService.class, AsyncCycle.OrderService.class)
                .web(WebApplicationType.NONE)
                .run("--spring.main.allow-circular-references=true")) {
            var injected = context.getBean(AsyncCycle.OrderService.class).loyalty;

            assertThat(AopUtils.isAopProxy(injected)).isTrue();
            assertThat(injected).isSameAs(context.getBean(AsyncCycle.LoyaltyService.class));
        }
    }
}
