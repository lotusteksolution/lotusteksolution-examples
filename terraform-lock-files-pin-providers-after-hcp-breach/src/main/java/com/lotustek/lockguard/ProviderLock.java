package com.lotustek.lockguard;

import java.util.List;

/** One provider block from .terraform.lock.hcl. */
public record ProviderLock(String address, String version, String constraints, List<String> hashes) {

    /** "registry.terraform.io/hashicorp/aws" -> "registry.terraform.io" */
    public String host() {
        return address.substring(0, address.indexOf('/'));
    }

    /** h1: hashes are recorded per platform that has run init or providers lock. */
    public long h1Count() {
        return hashes.stream().filter(h -> h.startsWith("h1:")).count();
    }
}
