package com.example.users.leaky;

import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Looks validated, but lets five kinds of bad input through. */
public record LeakyUserRequest(
        @NotNull @Size(min = 3, max = 20) String username,
        @NotBlank @Size(min = 8) String password,
        @NotBlank @Email String email,
        @Min(18) @Max(100) int age,
        @Pattern(regexp = "USER|ADMIN") String role,
        @NotNull Address address,
        @NotEmpty List<String> phones) {

    public record Address(@NotBlank String city, @NotBlank String zip) {
    }
}
