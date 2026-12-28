package com.example.shop.orders;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest(properties = "shop.gift-wrap=true")
@AutoConfigureMockMvc
class OrderApiTests {

    @Autowired
    MockMvcTester mvc;

    @Test
    void acceptsAnOrderForAProductInStock() {
        assertThat(mvc.post().uri("/orders/keyboard")).hasStatusOk().bodyJson()
                .isStrictlyEqualTo("""
                        {"productId":"keyboard","accepted":true,"giftWrapped":true}""");
    }

    @Test
    void refusesAnOrderForAProductOutOfStock() {
        assertThat(mvc.post().uri("/orders/monitor")).hasStatusOk().bodyJson()
                .isStrictlyEqualTo("""
                        {"productId":"monitor","accepted":false,"giftWrapped":false}""");
    }
}
