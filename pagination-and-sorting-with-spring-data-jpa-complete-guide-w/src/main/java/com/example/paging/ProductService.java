package com.example.paging;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Window;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private static final Limit SCROLL_SIZE = Limit.of(10);

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public Page<ProductResponse> findPage(String category, Pageable pageable) {
        Page<Product> page = category == null
                ? repository.findAll(pageable)
                : repository.findByCategory(category, pageable);
        return page.map(ProductResponse::from);
    }

    public Slice<ProductResponse> findSlice(Pageable pageable) {
        return repository.findSliceBy(pageable).map(ProductResponse::from);
    }

    public ScrollResponse scroll(BigDecimal afterPrice, Long afterId) {
        ScrollPosition position = afterPrice == null || afterId == null
                ? ScrollPosition.keyset()
                : ScrollPosition.forward(Map.of("price", afterPrice, "id", afterId));

        Window<Product> window = repository.findAllByOrderByPriceDescIdDesc(position, SCROLL_SIZE);
        List<ProductResponse> items = window.map(ProductResponse::from).getContent();

        if (!window.hasNext()) {
            return new ScrollResponse(items, null);
        }
        ProductResponse last = items.get(items.size() - 1);
        return new ScrollResponse(items, new ScrollResponse.Cursor(last.price(), last.id()));
    }
}
