package com.example.cycle;

import java.math.BigDecimal;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

class LazyCycle {

    @Service("orderService")
    static class OrderService {

        private final LoyaltyService loyalty;

        OrderService(LoyaltyService loyalty) {
            this.loyalty = loyalty;
        }

        BigDecimal place(String customer, BigDecimal price) {
            return loyalty.priceFor(customer, price);
        }

        BigDecimal totalSpentBy(String customer) {
            return new BigDecimal("600");
        }
    }

    @Service("loyaltyService")
    static class LoyaltyService {

        private final OrderService orders;

        LoyaltyService(@Lazy OrderService orders) {
            this.orders = orders;
        }

        BigDecimal priceFor(String customer, BigDecimal price) {
            boolean gold = orders.totalSpentBy(customer).intValue() >= 500;
            return gold ? price.multiply(new BigDecimal("0.90")) : price;
        }
    }
}
