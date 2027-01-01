package com.lotustek.account;

public final class AccountModels {

    private AccountModels() {
    }

    public enum Tier {
        STANDARD,
        PREMIUM
    }

    public record UserProfile(String name, Tier tier) {
    }

    public record TransactionStats(int count, long totalCents) {
    }

    public sealed interface AccountOutcome
            permits CompleteAccount, PartialAccount, AccountUnavailable {
    }

    public record CompleteAccount(UserProfile profile, TransactionStats transactions)
            implements AccountOutcome {
    }

    public record PartialAccount(UserProfile profile, String warning)
            implements AccountOutcome {
    }

    public record AccountUnavailable(String code, String detail)
            implements AccountOutcome {
    }

    public record SummaryResponse(int statusCode, String message) {
    }
}
