package com.example.paging;

import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.ScrollPosition;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Window;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // findAll(Pageable) is inherited from JpaRepository

    Page<Product> findByCategory(String category, Pageable pageable);

    Slice<Product> findSliceBy(Pageable pageable);

    Window<Product> findAllByOrderByPriceDescIdDesc(ScrollPosition position, Limit limit);
}
