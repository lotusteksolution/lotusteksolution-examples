package com.example.demo.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByNameContainingIgnoreCase(String text);

    List<Product> findByPriceLessThanEqualOrderByPriceAsc(BigDecimal max);

    @Query("select p from Product p where p.description is null")
    List<Product> findWithoutDescription();
}
