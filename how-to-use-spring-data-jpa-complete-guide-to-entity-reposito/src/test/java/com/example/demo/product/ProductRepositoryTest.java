package com.example.demo.product;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class ProductRepositoryTest {

    @Autowired
    ProductRepository products;

    @Autowired
    TestEntityManager entityManager;

    @Test
    void savesAndReadsBackFromTheDatabase() {
        Long id = products.save(new Product("Desk lamp", new BigDecimal("19.90"), null)).getId();
        entityManager.flush();
        entityManager.clear(); // forget the cached object, so findById really runs a select

        Product found = products.findById(id).orElseThrow();

        assertThat(found.getName()).isEqualTo("Desk lamp");
        assertThat(found.getPrice()).isEqualTo(new BigDecimal("19.90"));
    }

    @Test
    void derivedAndCustomQueriesWork() {
        products.save(new Product("Desk lamp", new BigDecimal("19.90"), null));
        products.save(new Product("Floor LAMP", new BigDecimal("79.00"), "Tall"));
        products.save(new Product("Chair", new BigDecimal("49.50"), "Oak"));

        assertThat(products.findByNameContainingIgnoreCase("lamp")).hasSize(2);
        assertThat(products.findByPriceLessThanEqualOrderByPriceAsc(new BigDecimal("50")))
                .extracting(Product::getName).containsExactly("Desk lamp", "Chair");
        assertThat(products.findWithoutDescription())
                .extracting(Product::getName).containsExactly("Desk lamp");
    }

    @Test
    void translatesExceptionsWithoutTheRepositoryAnnotation() {
        Product noPrice = new Product("Desk lamp", null, null);

        assertThatThrownBy(() -> products.saveAndFlush(noPrice))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
