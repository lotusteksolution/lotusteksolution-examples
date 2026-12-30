package com.example.invoice;

/** Optional: the app has no implementation of this by default. */
public interface AuditLog {

    void record(String entry);
}
