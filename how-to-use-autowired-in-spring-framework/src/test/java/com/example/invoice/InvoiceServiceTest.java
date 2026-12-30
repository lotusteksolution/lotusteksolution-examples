package com.example.invoice;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class InvoiceServiceTest {

    @Test
    void addsTaxWithoutStartingSpring() {
        InvoiceService service = new InvoiceService(new TaxRates());

        assertThat(service.total(new BigDecimal("100"), "DE")).isEqualByComparingTo("119.00");
    }
}
