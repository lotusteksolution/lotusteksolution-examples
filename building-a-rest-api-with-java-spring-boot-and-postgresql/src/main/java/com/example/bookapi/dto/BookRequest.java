package com.example.bookapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 200) String author,
        @NotNull @Pattern(regexp = "\\d{13}", message = "must be 13 digits") String isbn,
        @NotNull @Pattern(regexp = "[a-z]{2}", message = "must be a two-letter code") String language) {
}
