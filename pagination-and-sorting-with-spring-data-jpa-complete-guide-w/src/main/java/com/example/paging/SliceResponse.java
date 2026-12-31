package com.example.paging;

import java.util.List;

public record SliceResponse(List<ProductResponse> items, int page, boolean hasNext) {
}
