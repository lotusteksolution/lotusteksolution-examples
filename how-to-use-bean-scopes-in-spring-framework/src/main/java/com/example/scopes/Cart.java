package com.example.scopes;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

@Component
@SessionScope
public class Cart implements Serializable {

    private final ArrayList<String> items = new ArrayList<>();

    public synchronized void add(String item) {
        items.add(item);
    }

    public synchronized List<String> items() {
        return List.copyOf(items);
    }

    public synchronized List<String> takeAll() {
        List<String> taken = List.copyOf(items);
        items.clear();
        return taken;
    }
}
