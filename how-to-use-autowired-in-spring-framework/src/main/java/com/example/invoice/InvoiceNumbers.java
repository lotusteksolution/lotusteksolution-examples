package com.example.invoice;

import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class InvoiceNumbers {

    private final String prefix;
    private final AtomicInteger counter;

    @Autowired
    public InvoiceNumbers(@Value("${invoice.prefix:INV}") String prefix) {
        this(prefix, 1);
    }

    public InvoiceNumbers(String prefix, int firstNumber) {
        this.prefix = prefix;
        this.counter = new AtomicInteger(firstNumber);
    }

    public String next() {
        return prefix + "-" + counter.getAndIncrement();
    }
}
