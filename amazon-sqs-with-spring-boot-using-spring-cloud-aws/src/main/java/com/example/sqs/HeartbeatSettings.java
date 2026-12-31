package com.example.sqs;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.heartbeat")
public record HeartbeatSettings(int visibilitySeconds, Duration every, Duration maxJobTime) {
}
