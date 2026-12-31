package com.example.paging;

import java.math.BigDecimal;
import java.util.List;

public record ScrollResponse(List<ProductResponse> items, Cursor next) {

    // The price and id of the last row the client has seen
    public record Cursor(BigDecimal afterPrice, Long afterId) {
    }
}
