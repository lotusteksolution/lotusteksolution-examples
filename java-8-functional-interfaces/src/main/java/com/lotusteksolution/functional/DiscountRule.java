package com.lotusteksolution.functional;

import java.math.BigDecimal;

@FunctionalInterface
public interface DiscountRule {

    BigDecimal apply(BigDecimal price);

    default DiscountRule then(DiscountRule next) {
        return price -> next.apply(apply(price));
    }

    static DiscountRule amountOff(String amount) {
        return price -> price.subtract(new BigDecimal(amount));
    }

    static DiscountRule percentOff(int percent) {
        return price -> price.multiply(BigDecimal.valueOf(100 - percent, 2));
    }
}
