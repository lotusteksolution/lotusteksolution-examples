package com.example.account;

import java.util.Map;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class AccountService {

    private final Map<String, Account> accounts;

    public Account accept(Invitation invitation) {
        Account account = Account.builder()
                .id(UUID.randomUUID().toString())
                .email(invitation.email())
                .plan(invitation.plan())
                .apiToken(UUID.randomUUID().toString())
                .build();
        accounts.put(account.getId(), account);
        log.info("Created {}", account);
        return account;
    }
}
