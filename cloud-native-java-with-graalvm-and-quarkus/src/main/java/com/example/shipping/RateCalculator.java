package com.example.shipping;

import java.math.BigDecimal;

public interface RateCalculator {

    BigDecimal priceFor(int kg);
}
