package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.event.EventListener;

class EventFailureTest {

    static class BrokenListener {

        @EventListener
        void on(OrderPlaced event) {
            throw new IllegalStateException("points are down");
        }
    }

    @Test
    void aFailingListenerFailsTheCallerAfterTheOrderIsSaved() {
        new ApplicationContextRunner()
                .withBean(OrderHistory.class)
                .withBean(LoyaltyService.class)
                .withBean(OrderService.class)
                .withBean(BrokenListener.class)
                .run(context -> {
                    OrderService orders = context.getBean(OrderService.class);

                    assertThatThrownBy(() -> orders.place("ann", new BigDecimal("50")))
                            .hasMessage("points are down");
                    assertThat(context.getBean(OrderHistory.class).totalSpentBy("ann"))
                            .isEqualByComparingTo("50");
                });
    }
}
