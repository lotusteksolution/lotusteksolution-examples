package com.lotusteksolution.sequenced;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.PriorityQueue;
import java.util.SequencedCollection;
import java.util.SequencedMap;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** Every row of the table in the article is checked here. */
class SupportMatrixTest {

    private static final List<String> ABC = List.of("a", "b", "c");

    static Stream<SequencedCollection<String>> writableAtBothEnds() {
        return Stream.of(new ArrayList<>(ABC), new LinkedList<>(ABC), new ArrayDeque<>(ABC),
                new LinkedHashSet<>(ABC));
    }

    static Stream<SequencedCollection<String>> rejectAddFirst() {
        return Stream.of(new TreeSet<>(ABC), ABC, Arrays.asList("a", "b", "c"), Stream.of("a", "b", "c").toList(),
                Collections.unmodifiableSequencedCollection(new ArrayList<>(ABC)));
    }

    @ParameterizedTest
    @MethodSource("writableAtBothEnds")
    void acceptsNewElementsAtBothEnds(SequencedCollection<String> items) {
        items.addFirst("start");
        items.reversed().addFirst("end"); // first in the reversed view = last in the original
        assertEquals("start", items.getFirst());
        assertEquals("end", items.getLast());
    }

    @ParameterizedTest
    @MethodSource("rejectAddFirst")
    void readsBothEndsButRejectsAdds(SequencedCollection<String> items) {
        assertEquals("a", items.getFirst());
        assertEquals("c", items.getLast());
        assertEquals("c", items.reversed().getFirst());
        assertThrows(UnsupportedOperationException.class, () -> items.addFirst("z"));
        assertThrows(UnsupportedOperationException.class, () -> items.addLast("z"));
    }

    @Test
    void treeSetCanStillRemoveAtBothEnds() {
        TreeSet<String> sorted = new TreeSet<>(ABC);
        sorted.removeFirst();
        sorted.removeLast();
        assertEquals(Set.of("b"), sorted);
    }

    @Test
    void hashSetSetOfAndPriorityQueueAreNotSequenced() {
        for (Collection<String> items : List.of(new HashSet<>(ABC), Set.of("a"), new PriorityQueue<>(ABC))) {
            assertFalse(items instanceof SequencedCollection<?>);
        }
        for (Map<String, Integer> map : List.of(new HashMap<String, Integer>(), Map.of("a", 1))) {
            assertFalse(map instanceof SequencedMap<?, ?>);
        }
    }

    @Test
    void treeMapRejectsPutFirstButLinkedHashMapAcceptsIt() {
        SequencedMap<String, Integer> linked = new LinkedHashMap<>(Map.of("b", 2));
        linked.putFirst("z", 26);
        assertEquals("z", linked.firstEntry().getKey());

        SequencedMap<String, Integer> sorted = new TreeMap<>(Map.of("b", 2));
        assertThrows(UnsupportedOperationException.class, () -> sorted.putFirst("a", 1));
    }

    @Test
    void emptyCollectionsThrowButEmptyMapsReturnNull() {
        assertThrows(NoSuchElementException.class, () -> new ArrayList<String>().getFirst());
        assertThrows(NoSuchElementException.class, () -> new LinkedHashSet<String>().removeLast());
        assertNull(new LinkedHashMap<String, Integer>().firstEntry());
    }

    @Test
    void firstEntryIsAReadOnlySnapshot() {
        SequencedMap<String, Integer> stock = new LinkedHashMap<>(Map.of("mug", 5));
        assertThrows(UnsupportedOperationException.class, () -> stock.firstEntry().setValue(4));
    }
}
