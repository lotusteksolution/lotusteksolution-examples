package com.example.books;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateBookRequest(
        @NotBlank(message = "ISBN is required")
        @Pattern(regexp = "\\d{13}|", message = "ISBN must be 13 digits")
        String isbn,

        @NotBlank(message = "Title is required")
        String title,

        @NotBlank(message = "Author is required")
        String author) {
}
