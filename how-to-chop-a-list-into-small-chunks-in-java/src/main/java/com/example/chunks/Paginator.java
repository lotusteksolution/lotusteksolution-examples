package com.example.chunks;

import java.util.List;

/** Shows one page of an in-memory list at a time. Page numbers start at 1. */
public record Paginator<T>(List<T> items, int pageSize) {

    public Paginator {
        if (pageSize < 1) {
            throw new IllegalArgumentException("pageSize must be at least 1, was " + pageSize);
        }
        items = List.copyOf(items);
    }

    public List<T> page(int page) {
        long from = (page - 1L) * pageSize;
        if (from < 0 || from >= items.size()) {
            return List.of();
        }
        int to = (int) Math.min(from + pageSize, items.size());
        return items.subList((int) from, to);
    }

    public int totalPages() {
        return Math.ceilDiv(items.size(), pageSize);
    }

    public boolean hasNext(int page) {
        return page < totalPages();
    }

    public boolean hasPrevious(int page) {
        return page > 1;
    }
}
