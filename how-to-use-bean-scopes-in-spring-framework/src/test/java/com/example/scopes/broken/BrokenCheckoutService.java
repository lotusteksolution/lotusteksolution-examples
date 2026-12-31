package com.example.scopes.broken;

import java.util.List;

import com.example.scopes.Receipt;
import org.springframework.stereotype.Service;

@Service
public class BrokenCheckoutService {

    private final Receipt receipt; // prototype, but injected only once

    public BrokenCheckoutService(Receipt receipt) {
        this.receipt = receipt;
    }

    public Receipt checkout(List<String> items) {
        items.forEach(receipt::add);
        return receipt;
    }
}
