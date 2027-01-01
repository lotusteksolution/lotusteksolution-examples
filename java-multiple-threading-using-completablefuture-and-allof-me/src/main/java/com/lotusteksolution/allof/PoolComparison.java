package com.lotusteksolution.allof;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** The same 20 calls on the default pool and on virtual threads. */
public class PoolComparison {

    public static void main(String[] args) {
        TwentyCalls.main(args);
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            System.out.println("virtual threads: " + TwentyCalls.on(executor));
        }
    }
}
