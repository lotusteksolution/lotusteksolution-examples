package com.lotusteksolution.allof;

/** A blocking call to one shop: an HTTP request, a JDBC query, anything that waits. */
public interface QuoteClient {

    Quote fetch(String shop);
}
