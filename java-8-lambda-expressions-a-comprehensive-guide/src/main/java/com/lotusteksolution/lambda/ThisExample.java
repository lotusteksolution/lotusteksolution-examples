package com.lotusteksolution.lambda;

import java.util.function.Supplier;

public class ThisExample {

    Supplier<Object> fromLambda() {
        return () -> this; // the ThisExample instance
    }

    Supplier<Object> fromAnonymousClass() {
        return new Supplier<Object>() {
            @Override
            public Object get() {
                return this; // the anonymous Supplier itself
            }
        };
    }
}
