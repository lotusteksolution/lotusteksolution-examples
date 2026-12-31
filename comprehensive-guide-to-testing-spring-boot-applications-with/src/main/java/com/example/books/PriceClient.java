package com.example.books;

import java.math.BigDecimal;

public interface PriceClient {

    BigDecimal priceFor(String title);
}
