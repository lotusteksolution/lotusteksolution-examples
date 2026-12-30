package com.example.invoice;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest
@AutoConfigureMockMvc
class InvoiceApplicationTest {

    @Autowired
    MockMvcTester mvc;

    @Autowired
    InvoiceNumbers numbers;

    @Test
    void springConnectsTheWholeApp() {
        assertThat(mvc.get().uri("/invoices/total?net=100&country=DE"))
                .hasStatusOk()
                .hasBodyTextEqualTo("119.00");
    }

    @Test
    void springUsesTheAnnotatedConstructor() {
        assertThat(numbers.next()).isEqualTo("INV-1");
    }
}
