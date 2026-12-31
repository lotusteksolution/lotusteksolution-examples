package com.example.paging;

import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class ProductSort {

    private static final Set<String> ALLOWED = Set.of("id", "name", "price");

    private ProductSort() {
    }

    static Pageable safe(Pageable pageable) {
        Sort sort = pageable.getSort();

        for (Sort.Order order : sort) {
            if (!ALLOWED.contains(order.getProperty())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Cannot sort by '" + order.getProperty() + "'");
            }
        }

        // Products with the same price need a fixed order, so the id breaks the tie
        if (sort.getOrderFor("id") == null) {
            sort = sort.and(Sort.by("id"));
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }
}
