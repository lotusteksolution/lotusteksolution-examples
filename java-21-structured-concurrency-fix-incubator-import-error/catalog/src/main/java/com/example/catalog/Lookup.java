package com.example.catalog;

/** One blocking call to a downstream service, such as an HTTP request. */
@FunctionalInterface
public interface Lookup<T> {
    T fetch(String productId) throws Exception;
}
