package com.lotustek.lockguard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LockGuardTest {

    static final Path COMMITTED = Path.of("infra/.terraform.lock.hcl");
    final LockPolicy policy = LockPolicy.registryOnly(3);

    static String lock(String address, String version, String constraints, String... hashes) {
        StringBuilder sb = new StringBuilder("provider \"" + address + "\" {\n")
                .append("  version     = \"").append(version).append("\"\n")
                .append("  constraints = \"").append(constraints).append("\"\n")
                .append("  hashes = [\n");
        for (String h : hashes) {
            sb.append("    \"").append(h).append("\",\n");
        }
        return sb.append("  ]\n}\n").toString();
    }

    @Test
    void parsesTheCommittedLockFile() throws IOException {
        Map<String, ProviderLock> providers = LockFileParser.parse(Files.readString(COMMITTED));

        ProviderLock aws = providers.get("registry.terraform.io/hashicorp/aws");
        assertEquals("5.100.0", aws.version());
        assertEquals("~> 5.100", aws.constraints());
        assertEquals(6, aws.hashes().size());
        assertEquals(3, aws.h1Count());
        assertEquals(2, providers.size());
    }

    @Test
    void committedLockFilePassesThePolicy() throws IOException {
        Map<String, ProviderLock> providers = LockFileParser.parse(Files.readString(COMMITTED));
        assertEquals(List.of(), policy.check(providers));
    }

    @Test
    void rejectsProviderFromAnotherHost() {
        var providers = LockFileParser.parse(lock("mirror.example.net/hashicorp/aws", "5.100.0", "~> 5.100",
                "h1:a=", "h1:b=", "h1:c="));
        List<String> problems = policy.check(providers);
        assertEquals(1, problems.size());
        assertTrue(problems.get(0).contains("not an allowed registry"));
    }

    @Test
    void rejectsOpenEndedConstraint() {
        var providers = LockFileParser.parse(lock("registry.terraform.io/hashicorp/aws", "5.100.0", ">= 5.0",
                "h1:a=", "h1:b=", "h1:c="));
        assertTrue(policy.check(providers).get(0).contains("no upper bound"));
    }

    @Test
    void acceptsRangeWithUpperBound() {
        assertTrue(LockPolicy.hasUpperBound(">= 5.90, < 6.0"));
        assertTrue(LockPolicy.hasUpperBound("5.100.0"));
        assertTrue(!LockPolicy.hasUpperBound(">= 5.0"));
        assertTrue(!LockPolicy.hasUpperBound(null));
    }

    @Test
    void rejectsLockMadeOnOnlyOnePlatform() {
        var providers = LockFileParser.parse(lock("registry.terraform.io/hashicorp/aws", "5.100.0", "~> 5.100",
                "h1:onlymylaptop=", "zh:a", "zh:b", "zh:c"));
        assertTrue(policy.check(providers).get(0).contains("1 h1 hash(es), expected at least 3"));
    }

    @Test
    void flagsSilentVersionUpgrade() {
        var base = LockFileParser.parse(lock("registry.terraform.io/hashicorp/aws", "5.100.0", "~> 5.100", "h1:a="));
        var pr = LockFileParser.parse(lock("registry.terraform.io/hashicorp/aws", "5.101.0", "~> 5.100", "h1:z="));
        assertEquals(List.of("registry.terraform.io/hashicorp/aws: version 5.100.0 -> 5.101.0"),
                LockDiff.compare(base, pr));
    }

    @Test
    void flagsSwappedChecksumsForSameVersion() {
        var base = LockFileParser.parse(lock("registry.terraform.io/hashicorp/aws", "5.100.0", "~> 5.100",
                "h1:good=", "zh:good"));
        var pr = LockFileParser.parse(lock("registry.terraform.io/hashicorp/aws", "5.100.0", "~> 5.100",
                "h1:evil=", "zh:evil"));
        assertTrue(LockDiff.compare(base, pr).get(0).contains("checksums changed for the same version"));
    }

    @Test
    void addingPlatformHashesIsNotAChange() {
        var base = LockFileParser.parse(lock("registry.terraform.io/hashicorp/aws", "5.100.0", "~> 5.100",
                "h1:linux=", "zh:a"));
        var pr = LockFileParser.parse(lock("registry.terraform.io/hashicorp/aws", "5.100.0", "~> 5.100",
                "h1:linux=", "h1:mac=", "zh:a"));
        assertEquals(List.of(), LockDiff.compare(base, pr));
    }

    @Test
    void cliFailsOnUpgradeUnlessAllowed(@TempDir Path dir) throws IOException {
        Path base = dir.resolve("base.lock.hcl");
        Files.copy(COMMITTED, base);
        Path pr = dir.resolve("pr.lock.hcl");
        Files.writeString(pr, Files.readString(COMMITTED).replace("\"5.100.0\"", "\"5.101.0\""));

        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buf, true);

        assertEquals(0, LockGuard.run(new String[] {COMMITTED.toString(), base.toString()}, out));
        assertEquals(1, LockGuard.run(new String[] {pr.toString(), base.toString()}, out));
        assertTrue(buf.toString().contains("FAIL registry.terraform.io/hashicorp/aws: version 5.100.0 -> 5.101.0"));
        assertEquals(0, LockGuard.run(new String[] {pr.toString(), base.toString(), "--allow-upgrades"}, out));
    }
}
