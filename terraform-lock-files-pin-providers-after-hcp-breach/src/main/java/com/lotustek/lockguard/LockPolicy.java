package com.lotustek.lockguard;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Rules every committed lock file must follow. */
public record LockPolicy(Set<String> allowedHosts, int requiredPlatforms) {

    public static LockPolicy registryOnly(int requiredPlatforms) {
        return new LockPolicy(Set.of("registry.terraform.io"), requiredPlatforms);
    }

    public List<String> check(Map<String, ProviderLock> providers) {
        List<String> problems = new ArrayList<>();
        if (providers.isEmpty()) {
            problems.add("lock file has no provider blocks");
        }
        for (ProviderLock p : providers.values()) {
            if (!allowedHosts.contains(p.host())) {
                problems.add(p.address() + ": comes from " + p.host() + ", not an allowed registry");
            }
            if (!hasUpperBound(p.constraints())) {
                problems.add(p.address() + ": constraint \"" + p.constraints()
                        + "\" has no upper bound, use ~> or an exact version");
            }
            if (p.h1Count() < requiredPlatforms) {
                problems.add(p.address() + ": " + p.h1Count() + " h1 hash(es), expected at least "
                        + requiredPlatforms + " (run terraform providers lock for every platform)");
            }
        }
        return problems;
    }

    static boolean hasUpperBound(String constraints) {
        if (constraints == null || constraints.isBlank()) {
            return false;
        }
        for (String part : constraints.split(",")) {
            String c = part.strip();
            if (c.startsWith("~>") || c.startsWith("<") || c.startsWith("=")
                    || Character.isDigit(c.charAt(0))) {
                return true;
            }
        }
        return false;
    }
}
