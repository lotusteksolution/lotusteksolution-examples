package com.lotusteksolution.toolconfirmation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;

/** Plays back fixed replies, so the tests need no API key. The last reply repeats. */
class ScriptedChatModel implements ChatModel {

    private final Deque<AssistantMessage> replies = new ArrayDeque<>();
    final List<Prompt> prompts = new ArrayList<>();

    void script(AssistantMessage... messages) {
        replies.clear();
        prompts.clear();
        replies.addAll(List.of(messages));
    }

    static AssistantMessage text(String text) {
        return new AssistantMessage(text);
    }

    static AssistantMessage calls(AssistantMessage.ToolCall... calls) {
        return AssistantMessage.builder().content("").toolCalls(List.of(calls)).build();
    }

    static AssistantMessage.ToolCall call(String id, String tool, String orderId) {
        return new AssistantMessage.ToolCall(id, "function", tool, "{\"orderId\":\"" + orderId + "\"}");
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        prompts.add(prompt);
        AssistantMessage reply = replies.size() > 1 ? replies.poll() : replies.peek();
        return new ChatResponse(List.of(new Generation(reply)));
    }

    @Override
    public ChatOptions getOptions() {
        return ToolCallingChatOptions.builder().build();
    }
}
