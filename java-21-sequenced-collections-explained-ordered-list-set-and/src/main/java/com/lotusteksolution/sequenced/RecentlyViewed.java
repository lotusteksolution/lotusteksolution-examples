package com.lotusteksolution.sequenced;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.SequencedSet;

public class RecentlyViewed {

    private final SequencedSet<String> productIds = new LinkedHashSet<>();
    private final int limit;

    public RecentlyViewed(int limit) {
        this.limit = limit;
    }

    public void view(String productId) {
        productIds.addLast(productId); // add() would leave a repeat view in its old place
        if (productIds.size() > limit) {
            productIds.removeFirst();
        }
    }

    public List<String> newestFirst() {
        return List.copyOf(productIds.reversed());
    }
}
