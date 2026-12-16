package com.lotusteksolution.orders.before;

import com.lotusteksolution.orders.StockLevel;
import com.lotusteksolution.orders.after.InventoryClient;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
class LegacyAvailabilityApiTest {

    @Autowired
    TestRestTemplate rest;

    @MockitoBean
    InventoryClient inventory;

    @Test
    void returnsTheStockLevel() {
        given(inventory.getStock("KB-42")).willReturn(new StockLevel("KB-42", 7));

        ResponseEntity<StockLevel> response =
                rest.getForEntity("/availability/{sku}", StockLevel.class, "KB-42");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(new StockLevel("KB-42", 7));
    }
}
