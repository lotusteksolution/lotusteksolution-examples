package com.example.account;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

/** Proves the three bugs are real. */
class LeakyAccountTest {

    @Test
    void builderThrowsAwayTheDefaultValue() {
        LeakyAccount account = LeakyAccount.builder().email("ana@example.com").build();

        assertNull(account.getPlan());
    }

    @Test
    void toStringPrintsTheSecret() {
        LeakyAccount account = LeakyAccount.builder().apiToken("s3cret").build();

        assertTrue(account.toString().contains("s3cret"));
    }

    @Test
    void changingAFieldLosesTheObjectInAHashSet() {
        LeakyAccount account = LeakyAccount.builder().email("old@example.com").build();
        Set<LeakyAccount> online = new HashSet<>();
        online.add(account);

        account.setEmail("new@example.com");

        assertFalse(online.contains(account));
    }
}
