package com.lotusteksolution.sequenced;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.SequencedMap;
import java.util.SequencedSet;
import org.junit.jupiter.api.Test;

class OrderedSetAndMapTest {

    @Test
    void addKeepsTheOldPlaceButAddLastMoves() {
        SequencedSet<String> ids = new LinkedHashSet<>(List.of("book", "lamp", "mug"));

        ids.add("book");
        assertEquals("mug", ids.getLast());

        ids.addLast("book");
        assertEquals(List.of("lamp", "mug", "book"), List.copyOf(ids));
    }

    @Test
    void recentlyViewedMovesRepeatsAndDropsTheOldest() {
        RecentlyViewed recent = new RecentlyViewed(3);
        for (String id : List.of("book", "lamp", "mug", "book", "desk")) {
            recent.view(id);
        }
        assertEquals(List.of("desk", "book", "mug"), recent.newestFirst());
    }

    @Test
    void putKeepsTheOldPlaceSoLastEntryIsStale() {
        SequencedMap<String, Integer> map = new LinkedHashMap<>();
        map.put("PACKED", 1);
        map.put("ON_HOLD", 2);
        map.put("PACKED", 3);

        assertEquals("ON_HOLD", map.lastEntry().getKey());
    }

    @Test
    void timelineReportsTheStatusEnteredLast() {
        OrderTimeline timeline = new OrderTimeline();
        assertTrue(timeline.current().isEmpty());

        timeline.enter("PACKED", Instant.parse("2026-01-01T08:00:00Z"));
        timeline.enter("ON_HOLD", Instant.parse("2026-01-01T09:00:00Z"));
        timeline.enter("PACKED", Instant.parse("2026-01-01T10:00:00Z"));

        assertEquals("PACKED", timeline.current().orElseThrow());
        assertEquals(List.of("PACKED", "ON_HOLD"), timeline.newestFirst());
    }
}
