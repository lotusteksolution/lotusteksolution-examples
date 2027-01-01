package com.example.cycle;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

class LazyClassCycle {

    @Service("orderService")
    static class OrderService {

        OrderService(LoyaltyService loyalty) {
        }
    }

    @Lazy
    @Service("loyaltyService")
    static class LoyaltyService {

        LoyaltyService(OrderService orders) {
        }
    }
}
