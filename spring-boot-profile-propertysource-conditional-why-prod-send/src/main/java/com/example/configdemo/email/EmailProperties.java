package com.example.configdemo.email;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("email")
public record EmailProperties(
        @NotBlank @Email String from,
        @DefaultValue("") String subjectPrefix) {
}
