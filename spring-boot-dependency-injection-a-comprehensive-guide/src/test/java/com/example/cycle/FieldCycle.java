package com.example.cycle;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

class FieldCycle {

    @Service("orderService")
    static class OrderService {

        @Autowired
        LoyaltyService loyalty;
    }

    @Service("loyaltyService")
    static class LoyaltyService {

        @Autowired
        OrderService orders;
    }
}
