package com.lotustek.account;

import com.lotustek.account.AccountModels.AccountOutcome;
import com.lotustek.account.AccountModels.AccountUnavailable;
import com.lotustek.account.AccountModels.CompleteAccount;
import com.lotustek.account.AccountModels.PartialAccount;
import com.lotustek.account.AccountModels.SummaryResponse;
import com.lotustek.account.AccountModels.Tier;
import com.lotustek.account.AccountModels.TransactionStats;
import com.lotustek.account.AccountModels.UserProfile;

public final class AccountResponseMapper {

    private AccountResponseMapper() {
    }

    /**
     * Pure Java 21 finalized pattern matching (no preview flags required):
     * nested record patterns, guarded when clauses, null handling, and
     * compiler-verified exhaustiveness over a sealed interface.
     */
    public static SummaryResponse toResponse(AccountOutcome outcome) {
        return switch (outcome) {
            case null ->
                new SummaryResponse(400, "Missing account outcome");
            case CompleteAccount(
                    UserProfile(var name, var tier),
                    TransactionStats(var count, var totalCents))
                    when tier == Tier.PREMIUM && count > 0 ->
                new SummaryResponse(
                        200,
                        "VIP " + name + ": " + count + " transactions ($" + formatDollars(totalCents) + ")");
            case CompleteAccount(
                    UserProfile(var name, var tier),
                    TransactionStats(var count, var totalCents))
                    when count > 0 ->
                new SummaryResponse(
                        200,
                        name + " (" + tier + "): " + count + " transactions ($" + formatDollars(totalCents) + ")");
            case CompleteAccount(
                    UserProfile(var name, var tier),
                    TransactionStats(var count, var totalCents)) ->
                new SummaryResponse(200, "Welcome " + name + ", no transactions yet");
            case PartialAccount(UserProfile(var name, var tier), var warning) ->
                new SummaryResponse(
                        206,
                        "Welcome " + name + " (transactions unavailable: " + warning + ")");
            case AccountUnavailable(var code, var detail)
                    when "TIMEOUT".equals(code) ->
                new SummaryResponse(504, detail);
            case AccountUnavailable(var code, var detail) ->
                new SummaryResponse(503, detail);
        };
    }

    private static String formatDollars(long cents) {
        return String.format("%d.%02d", cents / 100, Math.abs(cents % 100));
    }
}
