package com.lotustek.account;

import com.lotustek.account.AccountModels.AccountOutcome;
import com.lotustek.account.AccountModels.AccountUnavailable;
import com.lotustek.account.AccountModels.CompleteAccount;
import com.lotustek.account.AccountModels.PartialAccount;
import com.lotustek.account.AccountModels.TransactionStats;
import com.lotustek.account.AccountModels.UserProfile;
import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Joiner;
import java.util.concurrent.StructuredTaskScope.Subtask;

public class AccountAggregator {

    private record StatePair(Subtask.State profile, Subtask.State transactions) {
    }

    /**
     * Fail-fast policy: both calls must succeed within the timeout.
     * If either subtask fails or the deadline expires, the sibling is interrupted immediately.
     */
    public AccountOutcome loadStrict(
            Callable<UserProfile> profileCall,
            Callable<TransactionStats> transactionsCall,
            Duration timeout) throws InterruptedException {

        try (var scope = StructuredTaskScope.open(
                Joiner.awaitAllSuccessfulOrThrow(),
                cfg -> cfg.withTimeout(timeout))) {

            Subtask<UserProfile> profileTask = scope.fork(profileCall);
            Subtask<TransactionStats> txTask = scope.fork(transactionsCall);

            scope.join();
            return new CompleteAccount(profileTask.get(), txTask.get());
        } catch (StructuredTaskScope.TimeoutException e) {
            return new AccountUnavailable(
                    "TIMEOUT", "Timed out after " + timeout.toMillis() + " ms");
        } catch (StructuredTaskScope.FailedException e) {
            return new AccountUnavailable("FAILED", rootMessage(e.getCause()));
        }
    }

    /**
     * Best-effort policy: waits for both subtasks within the timeout without cancelling on failure.
     * Returns PartialAccount if the profile succeeds while transactions fail.
     */
    public AccountOutcome loadResilient(
            Callable<UserProfile> profileCall,
            Callable<TransactionStats> transactionsCall,
            Duration timeout) throws InterruptedException {

        try (var scope = StructuredTaskScope.open(
                Joiner.awaitAll(),
                cfg -> cfg.withTimeout(timeout))) {

            Subtask<UserProfile> profileTask = scope.fork(profileCall);
            Subtask<TransactionStats> txTask = scope.fork(transactionsCall);

            scope.join();

            return switch (new StatePair(profileTask.state(), txTask.state())) {
                case StatePair(var p, var t)
                        when p == Subtask.State.SUCCESS && t == Subtask.State.SUCCESS ->
                    new CompleteAccount(profileTask.get(), txTask.get());
                case StatePair(var p, var t)
                        when p == Subtask.State.SUCCESS && t == Subtask.State.FAILED ->
                    new PartialAccount(profileTask.get(), rootMessage(txTask.exception()));
                case StatePair(var p, var t)
                        when p == Subtask.State.FAILED ->
                    new AccountUnavailable("FAILED", rootMessage(profileTask.exception()));
                case StatePair(var p, var t) ->
                    new AccountUnavailable("UNAVAILABLE", "Subtasks finished in state " + p + " / " + t);
            };
        } catch (StructuredTaskScope.TimeoutException e) {
            return new AccountUnavailable(
                    "TIMEOUT", "Timed out after " + timeout.toMillis() + " ms");
        }
    }

    private static String rootMessage(Throwable error) {
        if (error == null) {
            return "Unknown error";
        }
        String message = error.getMessage();
        return (message == null || message.isBlank())
                ? error.getClass().getSimpleName()
                : message;
    }
}
