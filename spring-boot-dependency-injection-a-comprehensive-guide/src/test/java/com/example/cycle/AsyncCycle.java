package com.example.cycle;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

class AsyncCycle {

    @Configuration
    @EnableAsync
    static class AsyncConfig {
    }

    @Service("orderService")
    static class OrderService {

        @Autowired
        LoyaltyService loyalty;
    }

    @Service("loyaltyService")
    static class LoyaltyService {

        @Autowired
        OrderService orders;

        @Async
        public void sendGoldCard(String customer) {
        }
    }
}
