package com.example.sesmail;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/email")
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    public record EmailAccepted(String messageId) {
    }

    @PostMapping("/send")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public EmailAccepted send(@Valid @RequestBody EmailRequest request) {
        return new EmailAccepted(emailService.send(request));
    }
}
