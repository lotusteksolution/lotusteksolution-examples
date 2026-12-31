package com.example.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

class AccountTest {

    private static Account.AccountBuilder ana() {
        return Account.builder().id("a-1").email("ana@example.com").apiToken("s3cret");
    }

    @Test
    void builderKeepsTheDefaultValue() {
        assertEquals(Plan.FREE, ana().build().getPlan());
    }

    @Test
    void anExplicitNullStillBeatsTheDefault() {
        assertNull(ana().plan(null).build().getPlan());
    }

    @Test
    void toStringHidesTheSecret() {
        assertEquals("Account(id=a-1, email=ana@example.com, plan=FREE)", ana().build().toString());
    }

    @Test
    void changingAFieldKeepsTheObjectInAHashSet() {
        Account account = ana().build();
        Set<Account> online = new HashSet<>();
        online.add(account);

        account.setEmail("new@example.com");

        assertTrue(online.contains(account));
    }

    @Test
    void missingRequiredFieldFailsInBuild() {
        NullPointerException error = assertThrows(NullPointerException.class,
                () -> Account.builder().id("a-1").build());

        assertEquals("email is marked non-null but is null", error.getMessage());
    }

    @Test
    void recordWithBuilderAppliesItsDefault() {
        assertEquals(new Invitation("ana@example.com", Plan.FREE),
                Invitation.builder().email("ana@example.com").build());
    }

    @Test
    void serviceStoresTheAcceptedAccount() {
        Map<String, Account> accounts = new HashMap<>();
        Account account = new AccountService(accounts)
                .accept(new Invitation("ana@example.com", Plan.PRO));

        assertSame(account, accounts.get(account.getId()));
        assertNotNull(account.getApiToken());
        assertFalse(account.toString().contains(account.getApiToken()));
    }
}
