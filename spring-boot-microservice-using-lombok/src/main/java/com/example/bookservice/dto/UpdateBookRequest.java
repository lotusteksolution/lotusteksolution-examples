package com.example.bookservice.dto;

public record UpdateBookRequest(
        String title,
        String author,
        Boolean available
) {
}
