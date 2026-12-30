package com.example.shipping;

import java.math.BigDecimal;

import io.quarkus.runtime.annotations.RegisterForReflection;

@RegisterForReflection
public class StandardRate implements RateCalculator {

    @Override
    public BigDecimal priceFor(int kg) {
        return new BigDecimal("4.00").add(new BigDecimal("0.50").multiply(BigDecimal.valueOf(kg)));
    }
}
