package com.lotustek.orders;

import java.util.concurrent.atomic.AtomicBoolean;

public final class TestAdvisoryLock {
    private static final AtomicBoolean GRANT_LOCK = new AtomicBoolean(true);

    private TestAdvisoryLock() {}

    public static void setGrantLock(boolean grant) {
        GRANT_LOCK.set(grant);
    }

    public static boolean tryLock(long key) {
        return GRANT_LOCK.get();
    }
}
