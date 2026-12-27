package com.lotustek.lockguard;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads the provider blocks that Terraform writes to .terraform.lock.hcl. */
public final class LockFileParser {

    private static final Pattern PROVIDER = Pattern.compile("^provider\\s+\"([^\"]+)\"\\s*\\{");
    private static final Pattern ATTR = Pattern.compile("^(version|constraints)\\s*=\\s*\"([^\"]*)\"");
    private static final Pattern QUOTED = Pattern.compile("\"([^\"]+)\"");

    private LockFileParser() {
    }

    public static Map<String, ProviderLock> parse(String text) {
        Map<String, ProviderLock> providers = new LinkedHashMap<>();
        String address = null;
        String version = null;
        String constraints = null;
        List<String> hashes = new ArrayList<>();
        boolean inHashes = false;

        for (String raw : text.split("\\R")) {
            String line = raw.strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            Matcher provider = PROVIDER.matcher(line);
            if (provider.find()) {
                address = provider.group(1);
                version = null;
                constraints = null;
                hashes = new ArrayList<>();
                continue;
            }
            if (address == null) {
                continue;
            }
            if (inHashes) {
                Matcher hash = QUOTED.matcher(line);
                while (hash.find()) {
                    hashes.add(hash.group(1));
                }
                if (line.startsWith("]")) {
                    inHashes = false;
                }
                continue;
            }
            Matcher attr = ATTR.matcher(line);
            if (attr.find()) {
                if (attr.group(1).equals("version")) {
                    version = attr.group(2);
                } else {
                    constraints = attr.group(2);
                }
            } else if (line.startsWith("hashes")) {
                Matcher hash = QUOTED.matcher(line);
                while (hash.find()) {
                    hashes.add(hash.group(1));
                }
                inHashes = !line.endsWith("]");
            } else if (line.equals("}")) {
                providers.put(address, new ProviderLock(address, version, constraints, List.copyOf(hashes)));
                address = null;
            }
        }
        return providers;
    }
}
