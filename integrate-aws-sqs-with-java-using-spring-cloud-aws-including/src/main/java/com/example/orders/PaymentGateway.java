package com.example.orders;

import org.springframework.stereotype.Component;

/** Stands in for a real payment API, with a switch to simulate an outage. */
@Component
public class PaymentGateway {

    private volatile boolean down;

    public void capture(String orderId) {
        if (down) {
            throw new IllegalStateException("Payment API is down, could not charge " + orderId);
        }
    }

    public void setDown(boolean down) {
        this.down = down;
    }
}
