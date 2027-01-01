package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class OrderServiceTest {

    private final OrderHistory history = new OrderHistory();
    private final List<Object> published = new ArrayList<>();
    private final OrderService orders =
            new OrderService(history, new LoyaltyService(history), published::add);

    @Test
    void goldCustomersPayTenPercentLess() {
        orders.place("ann", new BigDecimal("500"));

        Order second = orders.place("ann", new BigDecimal("100"));

        assertThat(second.total()).isEqualByComparingTo("90");
        assertThat(published).hasSize(2);
    }
}
