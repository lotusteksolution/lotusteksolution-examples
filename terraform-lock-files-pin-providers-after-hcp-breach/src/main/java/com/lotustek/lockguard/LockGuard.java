package com.lotustek.lockguard;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Usage: java -jar lockguard.jar LOCK_FILE [BASELINE_LOCK_FILE] [--allow-upgrades]
 * Exit code 0 = pass, 1 = policy failed, 2 = bad usage.
 */
public final class LockGuard {

    static final int REQUIRED_PLATFORMS = 3; // linux_amd64, darwin_arm64, windows_amd64

    public static void main(String[] args) throws IOException {
        System.exit(run(args, System.out));
    }

    static int run(String[] args, PrintStream out) throws IOException {
        List<String> files = new ArrayList<>();
        boolean allowUpgrades = false;
        for (String arg : args) {
            if (arg.equals("--allow-upgrades")) {
                allowUpgrades = true;
            } else {
                files.add(arg);
            }
        }
        if (files.isEmpty() || files.size() > 2) {
            out.println("usage: lockguard LOCK_FILE [BASELINE_LOCK_FILE] [--allow-upgrades]");
            return 2;
        }

        Map<String, ProviderLock> current = LockFileParser.parse(Files.readString(Path.of(files.get(0))));
        List<String> problems = new ArrayList<>(LockPolicy.registryOnly(REQUIRED_PLATFORMS).check(current));

        if (files.size() == 2 && !allowUpgrades) {
            Map<String, ProviderLock> baseline = LockFileParser.parse(Files.readString(Path.of(files.get(1))));
            problems.addAll(LockDiff.compare(baseline, current));
        }

        problems.forEach(p -> out.println("FAIL " + p));
        if (problems.isEmpty()) {
            out.println("OK " + current.size() + " provider(s) pinned");
            return 0;
        }
        return 1;
    }
}
