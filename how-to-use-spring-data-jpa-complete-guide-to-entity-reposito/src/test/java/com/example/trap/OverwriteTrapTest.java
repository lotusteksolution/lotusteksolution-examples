package com.example.trap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Proves what goes wrong when the entity itself is the request body. */
@SpringBootTest
@AutoConfigureMockMvc
class OverwriteTrapTest {

    @Autowired
    MockMvcTester mvc;

    @Autowired
    NaiveProductRepository products;

    @BeforeEach
    void emptyTable() {
        products.deleteAll();
    }

    @Test
    void postWithAnExistingIdOverwritesTheRow() {
        Long lampId = products.save(product("Desk lamp", 19.90)).getId();

        assertThat(mvc.post().uri("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"id": %d, "name": "Chair"}
                        """.formatted(lampId)))
                .hasStatusOk();

        assertThat(products.count()).isEqualTo(1); // nothing was created
        NaiveProduct row = products.findById(lampId).orElseThrow();
        assertThat(row.getName()).isEqualTo("Chair"); // the lamp is gone
        assertThat(row.getPrice()).isNull();          // and so is its price
    }

    @Test
    void saveWithAnUnknownIdFails() {
        NaiveProduct chair = product("Chair", 49.50);
        chair.setId(999_999L);

        assertThatThrownBy(() -> products.save(chair))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }

    @Test
    void doublePricesDoNotAddUp() {
        products.save(product("Sticker", 0.10));
        products.save(product("Pin", 0.20));

        double total = products.findAll().stream().mapToDouble(NaiveProduct::getPrice).reduce(0, Double::sum);

        assertThat(total).isEqualTo(0.30000000000000004);
    }

    private static NaiveProduct product(String name, Double price) {
        NaiveProduct product = new NaiveProduct();
        product.setName(name);
        product.setPrice(price);
        return product;
    }
}
