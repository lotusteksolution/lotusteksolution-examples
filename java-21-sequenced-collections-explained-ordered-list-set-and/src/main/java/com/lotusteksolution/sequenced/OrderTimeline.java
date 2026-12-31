package com.lotusteksolution.sequenced;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SequencedMap;

public class OrderTimeline {

    private final SequencedMap<String, Instant> statuses = new LinkedHashMap<>();

    public void enter(String status, Instant at) {
        statuses.putLast(status, at); // put() would keep a repeated status in its old place
    }

    public Optional<String> current() {
        return Optional.ofNullable(statuses.lastEntry()).map(Map.Entry::getKey);
    }

    public List<String> newestFirst() {
        return List.copyOf(statuses.reversed().sequencedKeySet());
    }
}
