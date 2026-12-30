package com.example.sesmail;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** html is optional; text is always sent so every mail client can show something. */
public record EmailRequest(
        @NotBlank @Email String to,
        @NotBlank String subject,
        @NotBlank String text,
        String html) {
}
