package com.example.scopes;

import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

@Component
@RequestScope
public class RequestInfo {

    private final String id = UUID.randomUUID().toString();

    public String id() {
        return id;
    }
}
