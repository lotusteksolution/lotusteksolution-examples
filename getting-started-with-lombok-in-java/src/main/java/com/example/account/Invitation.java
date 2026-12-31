package com.example.account;

import lombok.Builder;

@Builder
public record Invitation(String email, Plan plan) {

    public Invitation {
        if (plan == null) {
            plan = Plan.FREE;
        }
    }
}
