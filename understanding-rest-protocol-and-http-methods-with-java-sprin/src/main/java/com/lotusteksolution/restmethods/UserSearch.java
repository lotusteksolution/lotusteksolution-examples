package com.lotusteksolution.restmethods;

import jakarta.validation.constraints.NotBlank;

public record UserSearch(@NotBlank String emailDomain) {
}
