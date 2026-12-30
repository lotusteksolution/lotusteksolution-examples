package com.example.notify;

/** A queued notification. The content is null when the message could not be parsed. */
public record Envelope(String id, Notification content) {}
