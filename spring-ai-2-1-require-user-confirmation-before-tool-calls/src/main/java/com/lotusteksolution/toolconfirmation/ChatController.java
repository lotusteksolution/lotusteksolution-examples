package com.lotusteksolution.toolconfirmation;

import java.util.Set;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    public record Question(String text) {
    }

    public record Decision(Set<String> approved) {
        public Decision {
            approved = approved == null ? Set.of() : approved;
        }
    }

    private final SupportAssistant assistant;

    public ChatController(SupportAssistant assistant) {
        this.assistant = assistant;
    }

    @PostMapping("/chat")
    public ChatReply chat(@RequestBody Question question, HttpSession session) {
        return assistant.ask(session.getId(), question.text());
    }

    @PostMapping("/approvals/{id}")
    public ChatReply decide(@PathVariable String id, @RequestBody Decision decision, HttpSession session) {
        return assistant.decide(session.getId(), id, decision.approved());
    }
}
