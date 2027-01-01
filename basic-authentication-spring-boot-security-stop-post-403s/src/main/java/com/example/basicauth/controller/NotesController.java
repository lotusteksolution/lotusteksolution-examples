package com.example.basicauth.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api")
public class NotesController {

    private final AtomicLong nextId = new AtomicLong(1);
    private final List<Note> notes = new CopyOnWriteArrayList<>(List.of(
            new Note(nextId.getAndIncrement(), "Rotate staging credentials", "admin")
    ));

    public record CreateNoteRequest(String title) {
    }

    public record Note(long id, String title, String author) {
    }

    @GetMapping("/public/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "authentication", "none");
    }

    @GetMapping("/notes")
    public Map<String, Object> listNotes(Authentication authentication) {
        return Map.of(
                "user", authentication.getName(),
                "notes", List.copyOf(notes)
        );
    }

    @PostMapping("/notes")
    @ResponseStatus(HttpStatus.CREATED)
    public Note createNote(@RequestBody CreateNoteRequest request, Authentication authentication) {
        Note note = new Note(nextId.getAndIncrement(), request.title(), authentication.getName());
        notes.add(note);
        return note;
    }

    @GetMapping("/admin/audit")
    public Map<String, Object> adminAudit(Authentication authentication) {
        return Map.of(
                "viewer", authentication.getName(),
                "totalNotes", notes.size()
        );
    }
}
