package com.example.account;

import java.util.HashMap;

public class Main {
    public static void main(String[] args) {
        AccountService service = new AccountService(new HashMap<>());

        Invitation invitation = Invitation.builder()
                .email("ana@example.com")
                .build();

        Account account = service.accept(invitation);
        account.setPlan(Plan.PRO);

        System.out.println(account.getEmail() + " is on " + account.getPlan());
    }
}
