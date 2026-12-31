package com.example.orders;

public interface OrderProcessor {

    void process(OrderEvent event);
}
