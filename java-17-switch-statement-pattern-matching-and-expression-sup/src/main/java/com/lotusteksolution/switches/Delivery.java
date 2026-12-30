package com.lotusteksolution.switches;

import java.util.function.Function;

public sealed interface Delivery {

    record Courier(String address) implements Delivery {
        @Override
        public <R> R match(Function<Courier, R> courier, Function<Pickup, R> pickup, Function<Download, R> download) {
            return courier.apply(this);
        }
    }

    record Pickup(String store) implements Delivery {
        @Override
        public <R> R match(Function<Courier, R> courier, Function<Pickup, R> pickup, Function<Download, R> download) {
            return pickup.apply(this);
        }
    }

    record Download(String url) implements Delivery {
        @Override
        public <R> R match(Function<Courier, R> courier, Function<Pickup, R> pickup, Function<Download, R> download) {
            return download.apply(this);
        }
    }

    /** One function per type. Forget one and the caller does not compile. */
    <R> R match(Function<Courier, R> courier, Function<Pickup, R> pickup, Function<Download, R> download);
}
