package com.lotusteksolution.toolconfirmation;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.lotusteksolution.toolconfirmation.ChatReply.PendingCall;
import com.lotusteksolution.toolconfirmation.PendingApprovals.PendingApproval;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallDecision;
import org.springframework.ai.model.tool.ToolCallDecisions;
import org.springframework.ai.model.tool.ToolCallLimitExceededException;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.stereotype.Service;

@Service
public class SupportAssistant {

    private final ChatClient chatClient;
    private final ToolCallingManager toolCallingManager;
    private final PendingApprovals approvals;
    private final OrderTools orderTools;

    public SupportAssistant(ChatClient.Builder builder, ToolCallingManager toolCallingManager,
            PendingApprovals approvals, OrderTools orderTools) {
        this.chatClient = builder
                .defaultSystem("You help customers with their orders.")
                .defaultTools(orderTools)
                .build();
        this.toolCallingManager = toolCallingManager;
        this.approvals = approvals;
        this.orderTools = orderTools;
    }

    public ChatReply ask(String owner, String text) {
        return send(owner, List.of(new UserMessage(text)));
    }

    private ChatReply send(String owner, List<Message> conversation) {
        ChatResponse reply = chatClient.prompt()
                .messages(conversation)
                .call()
                .chatResponse();

        List<String> awaiting = ToolCallDecisions.awaitingDecision(reply);
        if (awaiting.isEmpty()) {
            return ChatReply.answered(reply.getResult().getOutput().getText());
        }

        String approvalId = approvals.save(new PendingApproval(owner, conversation, reply));
        return ChatReply.needsApproval(approvalId, describe(reply, awaiting));
    }

    private List<PendingCall> describe(ChatResponse reply, List<String> awaiting) {
        AssistantMessage message = reply.getResult().getOutput();
        List<String> keys = ToolCallDecisions.toolCallKeys(message);
        List<PendingCall> calls = new ArrayList<>();
        for (int i = 0; i < keys.size(); i++) {
            if (awaiting.contains(keys.get(i))) {
                AssistantMessage.ToolCall call = message.getToolCalls().get(i);
                calls.add(new PendingCall(keys.get(i), call.name(), call.arguments()));
            }
        }
        return calls;
    }

    public ChatReply decide(String owner, String approvalId, Set<String> approvedKeys) {
        PendingApproval pending = approvals.take(approvalId, owner);

        ToolCallingChatOptions options = ToolCallingChatOptions.builder()
                .toolCallbacks(ToolCallbacks.from(orderTools))
                .build();
        Prompt prompt = new Prompt(pending.conversation(), options);

        try {
            ToolExecutionResult result = toolCallingManager.executeToolCalls(
                    prompt, pending.reply(), decisions(pending.reply(), approvedKeys));
            return send(owner, result.conversationHistory());
        }
        catch (ToolCallLimitExceededException ex) {
            return ChatReply.answered(ex.buildGeneration().getOutput().getText());
        }
    }

    /** Every call in the reply needs a decision. What the user did not approve is denied. */
    private ToolCallDecisions decisions(ChatResponse reply, Set<String> approvedKeys) {
        List<String> awaiting = ToolCallDecisions.awaitingDecision(reply);
        List<ToolCallDecision> decisions = new ArrayList<>();
        for (String key : ToolCallDecisions.toolCallKeys(reply.getResult().getOutput())) {
            boolean allowed = !awaiting.contains(key) || approvedKeys.contains(key);
            decisions.add(allowed
                    ? ToolCallDecision.allow(key)
                    : ToolCallDecision.deny(key, "The user declined this. Do not try it again."));
        }
        return new ToolCallDecisions(decisions);
    }
}
