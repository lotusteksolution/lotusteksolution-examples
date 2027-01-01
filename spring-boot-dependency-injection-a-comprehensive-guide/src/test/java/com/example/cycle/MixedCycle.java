package com.example.cycle;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

class MixedCycle {

    @Service("orderService")
    static class OrderService {

        final LoyaltyService loyalty;

        OrderService(LoyaltyService loyalty) {
            this.loyalty = loyalty;
        }
    }

    @Service("loyaltyService")
    static class LoyaltyService {

        @Autowired
        OrderService orders;
    }
}
