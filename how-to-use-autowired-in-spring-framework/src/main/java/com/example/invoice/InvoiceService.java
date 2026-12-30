package com.example.invoice;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Service;

@Service
public class InvoiceService {

    private final TaxRates taxRates;

    public InvoiceService(TaxRates taxRates) {
        this.taxRates = taxRates;
    }

    public BigDecimal total(BigDecimal net, String country) {
        BigDecimal tax = net.multiply(taxRates.rateFor(country));
        return net.add(tax).setScale(2, RoundingMode.HALF_UP);
    }
}
