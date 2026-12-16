package com.lotusteksolution.toolconfirmation;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class PendingApprovals {

    public record PendingApproval(String owner, List<Message> conversation, ChatResponse reply) {
    }

    private final Map<String, PendingApproval> pendingById = new ConcurrentHashMap<>();

    public String save(PendingApproval pending) {
        String id = UUID.randomUUID().toString();
        pendingById.put(id, pending);
        return id;
    }

    /** Returns the pending approval once, and only to the user it belongs to. */
    public PendingApproval take(String id, String owner) {
        PendingApproval pending = pendingById.get(id);
        if (pending == null || !pending.owner().equals(owner) || !pendingById.remove(id, pending)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No pending approval with this id");
        }
        return pending;
    }
}
