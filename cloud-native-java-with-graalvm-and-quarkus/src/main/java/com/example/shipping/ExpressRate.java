package com.example.shipping;

import java.math.BigDecimal;

import io.quarkus.runtime.annotations.RegisterForReflection;

@RegisterForReflection
public class ExpressRate implements RateCalculator {

    @Override
    public BigDecimal priceFor(int kg) {
        return new BigDecimal("9.00").add(new BigDecimal("1.25").multiply(BigDecimal.valueOf(kg)));
    }
}
