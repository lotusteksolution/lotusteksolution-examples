package com.example.jwtsecurity.security;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("jwt")
public record JwtProperties(String secret, String issuer, Duration expiresIn) {
}
