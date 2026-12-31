package com.example.scopes;

import java.util.List;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
public class CheckoutService {

    private final ObjectProvider<Receipt> receipts;

    public CheckoutService(ObjectProvider<Receipt> receipts) {
        this.receipts = receipts;
    }

    public Receipt checkout(List<String> items) {
        Receipt receipt = receipts.getObject(); // a new Receipt on every call
        items.forEach(receipt::add);
        return receipt;
    }
}
