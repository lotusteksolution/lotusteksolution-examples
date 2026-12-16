package com.lotusteksolution.toolconfirmation;

import java.util.List;

/** Either a final answer, or an approval id with the calls the user has to review. */
public record ChatReply(String answer, String approvalId, List<PendingCall> pendingCalls) {

    public record PendingCall(String key, String tool, String arguments) {
    }

    static ChatReply answered(String answer) {
        return new ChatReply(answer, null, List.of());
    }

    static ChatReply needsApproval(String approvalId, List<PendingCall> pendingCalls) {
        return new ChatReply(null, approvalId, pendingCalls);
    }
}
