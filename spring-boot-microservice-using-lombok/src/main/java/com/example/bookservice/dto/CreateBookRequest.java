package com.example.bookservice.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateBookRequest(
        @NotBlank(message = "title is required") String title,
        @NotBlank(message = "author is required") String author
) {
}
