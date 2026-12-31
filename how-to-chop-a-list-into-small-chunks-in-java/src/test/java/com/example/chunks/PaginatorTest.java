package com.example.chunks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class PaginatorTest {

    private final List<Integer> numbers = IntStream.rangeClosed(1, 20).boxed().toList();
    private final Paginator<Integer> paginator = new Paginator<>(numbers, 6);

    @Test
    void returnsOnePageAndItsMetadata() {
        assertEquals(List.of(7, 8, 9, 10, 11, 12), paginator.page(2));
        assertEquals(List.of(19, 20), paginator.page(4));
        assertEquals(4, paginator.totalPages());
        assertTrue(paginator.hasNext(3));
        assertFalse(paginator.hasNext(4));
        assertFalse(paginator.hasPrevious(1));
    }

    @Test
    void pagesOutOfRangeAreEmpty() {
        assertEquals(List.of(), paginator.page(5));
        assertEquals(List.of(), paginator.page(0));
        assertEquals(List.of(), paginator.page(-1));
    }

    @Test
    void hugePageNumberDoesNotWrapAroundToPageOne() {
        int page = 1_073_741_825;
        int pageSize = 4;

        assertEquals(0, (page - 1) * pageSize); // int maths: looks like page 1
        assertEquals(List.of(), new Paginator<>(numbers, pageSize).page(page));
    }

    @Test
    void pageSizeZeroIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Paginator<>(numbers, 0));
    }
}
