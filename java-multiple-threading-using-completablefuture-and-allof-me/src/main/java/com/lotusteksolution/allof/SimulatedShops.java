package com.lotusteksolution.allof;

import java.time.Duration;

/** Stands in for a real API: waits, then answers. */
public class SimulatedShops implements QuoteClient {

    private final Duration delay;

    public SimulatedShops(Duration delay) {
        this.delay = delay;
    }

    @Override
    public Quote fetch(String shop) {
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while calling " + shop, e);
        }
        return new Quote(shop, 1000 + shop.length());
    }
}
