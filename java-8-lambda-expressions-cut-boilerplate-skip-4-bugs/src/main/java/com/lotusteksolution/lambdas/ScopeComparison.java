package com.lotusteksolution.lambdas;

import java.util.function.Supplier;

public class ScopeComparison {

    Supplier<Object> fromLambda() {
        return () -> this; // refers to the enclosing ScopeComparison instance
    }

    Supplier<Object> fromAnonymousClass() {
        return new Supplier<Object>() {
            @Override
            public Object get() {
                return this; // refers to the anonymous Supplier instance itself
            }
        };
    }
}
