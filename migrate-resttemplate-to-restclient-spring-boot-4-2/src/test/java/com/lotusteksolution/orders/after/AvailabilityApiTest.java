package com.lotusteksolution.orders.after;

import com.lotusteksolution.orders.StockLevel;
import com.lotusteksolution.orders.StockNotFoundException;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.mockito.BDDMockito.given;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class AvailabilityApiTest {

    @Autowired
    RestTestClient rest;

    @MockitoBean
    InventoryClient inventory;

    @Test
    void returnsTheStockLevel() {
        given(inventory.getStock("KB-42")).willReturn(new StockLevel("KB-42", 7));

        rest.get().uri("/availability/{sku}", "KB-42")
                .exchange()
                .expectStatus().isOk()
                .expectBody(StockLevel.class).isEqualTo(new StockLevel("KB-42", 7));
    }

    @Test
    void returns404ForAnUnknownSku() {
        given(inventory.getStock("NOPE")).willThrow(new StockNotFoundException("NOPE"));

        rest.get().uri("/availability/{sku}", "NOPE")
                .exchange()
                .expectStatus().isNotFound();
    }
}
