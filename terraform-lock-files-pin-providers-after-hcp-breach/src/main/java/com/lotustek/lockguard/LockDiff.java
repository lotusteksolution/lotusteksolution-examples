package com.lotustek.lockguard;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Compares the lock file in a pull request with the one on the main branch. */
public final class LockDiff {

    private LockDiff() {
    }

    public static List<String> compare(Map<String, ProviderLock> baseline, Map<String, ProviderLock> current) {
        List<String> changes = new ArrayList<>();
        for (ProviderLock now : current.values()) {
            ProviderLock before = baseline.get(now.address());
            if (before == null) {
                changes.add(now.address() + ": new provider " + now.version());
            } else if (!before.version().equals(now.version())) {
                changes.add(now.address() + ": version " + before.version() + " -> " + now.version());
            } else if (!now.hashes().containsAll(before.hashes())) {
                // Same version, different checksums: the package changed under the same number.
                changes.add(now.address() + ": checksums changed for the same version " + now.version());
            }
        }
        for (String address : baseline.keySet()) {
            if (!current.containsKey(address)) {
                changes.add(address + ": provider removed");
            }
        }
        return changes;
    }
}
