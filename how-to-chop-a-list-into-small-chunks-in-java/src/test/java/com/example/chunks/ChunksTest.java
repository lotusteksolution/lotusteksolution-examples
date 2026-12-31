package com.example.chunks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.stream.Gatherers;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class ChunksTest {

    private final List<Integer> numbers = new ArrayList<>(List.of(1, 2, 3, 4, 5, 6, 7));

    @Test
    void everyApproachGivesTheSameChunks() {
        List<List<Integer>> expected = List.of(List.of(1, 2, 3), List.of(4, 5, 6), List.of(7));

        assertEquals(expected, Chunks.chunk(numbers, 3));
        assertEquals(expected, Chunks.chunkCopies(numbers, 3));
        assertEquals(expected, Chunks.chunkViews(numbers, 3));
    }

    @Test
    void emptyListGivesNoChunks() {
        assertEquals(List.of(), Chunks.chunk(List.of(), 3));
        assertEquals(List.of(), Chunks.chunkCopies(List.of(), 3));
        assertEquals(List.of(), Chunks.chunkViews(List.of(), 3));
    }

    @Test
    void sizeZeroIsRejectedInsteadOfLoopingForever() {
        assertThrows(IllegalArgumentException.class, () -> Chunks.chunk(numbers, 0));
        assertThrows(IllegalArgumentException.class, () -> Chunks.chunkCopies(numbers, 0));
        assertThrows(IllegalArgumentException.class, () -> Chunks.chunkViews(numbers, 0));
        assertThrows(IllegalArgumentException.class, () -> Chunks.splitInto(numbers, 0));
    }

    @Test
    void viewsBreakWhenTheOriginalListChanges() {
        List<List<Integer>> views = Chunks.chunkViews(numbers, 3);

        numbers.clear();

        assertThrows(ConcurrentModificationException.class, () -> views.get(0).get(0));
    }

    @Test
    void writingToAViewChangesTheOriginalList() {
        Chunks.chunkViews(numbers, 3).get(0).set(0, 99);

        assertEquals(99, numbers.get(0));
    }

    @Test
    void copiesSurviveWhenTheOriginalListChanges() {
        List<List<Integer>> gathered = Chunks.chunk(numbers, 3);
        List<List<Integer>> copied = Chunks.chunkCopies(numbers, 3);

        numbers.clear();

        assertEquals(List.of(1, 2, 3), gathered.get(0));
        assertEquals(List.of(1, 2, 3), copied.get(0));
    }

    @Test
    void gatheredChunksAreReadOnlyButCopiesAreNot() {
        assertThrows(UnsupportedOperationException.class,
                () -> Chunks.chunk(numbers, 3).get(0).add(8));

        List<Integer> copy = Chunks.chunkCopies(numbers, 3).get(0);
        copy.add(8);
        assertEquals(List.of(1, 2, 3, 8), copy);
    }

    @Test
    void windowFixedKeepsNulls() {
        List<String> names = Arrays.asList("Ann", null, "Bob");

        assertEquals(Arrays.asList("Ann", null), Chunks.chunk(names, 2).get(0));
        assertThrows(NullPointerException.class, () -> List.copyOf(names.subList(0, 2)));
    }

    @Test
    void windowFixedReservesTheWholeWindowUpFront() {
        assertThrows(OutOfMemoryError.class, () -> Chunks.chunk(numbers, Integer.MAX_VALUE));
        assertEquals(1, Chunks.chunkCopies(numbers, Integer.MAX_VALUE).size());
    }

    @Test
    void windowFixedWorksOnAnEndlessStream() {
        List<List<Integer>> firstTwo = Stream.iterate(1, n -> n + 1)
                .gather(Gatherers.windowFixed(3))
                .limit(2)
                .toList();

        assertEquals(List.of(List.of(1, 2, 3), List.of(4, 5, 6)), firstTwo);
    }

    @Test
    void splitIntoKeepsThePartsBalanced() {
        List<Integer> ten = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

        assertEquals(
                List.of(List.of(1, 2), List.of(3, 4, 5), List.of(6, 7), List.of(8, 9, 10)),
                Chunks.splitInto(ten, 4));
        assertEquals(
                List.of(List.of(1, 2, 3), List.of(4, 5, 6), List.of(7, 8, 9), List.of(10)),
                Chunks.chunk(ten, 3));
    }
}
