package com.example.paging;

import java.math.BigDecimal;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.data.web.SortDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    // Numbered pages: 2 queries (rows + count)
    @GetMapping
    public PagedModel<ProductResponse> page(
            @RequestParam(required = false) String category,
            @SortDefault(sort = "price", direction = Sort.Direction.DESC) Pageable pageable) {
        return new PagedModel<>(service.findPage(category, ProductSort.safe(pageable)));
    }

    // Previous / next buttons: 1 query
    @GetMapping("/slice")
    public SliceResponse slice(Pageable pageable) {
        Slice<ProductResponse> slice = service.findSlice(ProductSort.safe(pageable));
        return new SliceResponse(slice.getContent(), slice.getNumber(), slice.hasNext());
    }

    // Infinite scroll: 1 query, no OFFSET
    @GetMapping("/scroll")
    public ScrollResponse scroll(@RequestParam(required = false) BigDecimal afterPrice,
                                 @RequestParam(required = false) Long afterId) {
        return service.scroll(afterPrice, afterId);
    }
}
