package com.example.notify;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NotificationController {

    private final NotificationSenderFactory factory;

    public NotificationController(NotificationSenderFactory factory) {
        this.factory = factory;
    }

    @PostMapping("/notify/{channel}")
    public Receipt send(@PathVariable String channel, @RequestBody NotificationRequest request) {
        return factory.get(Channel.from(channel)).send(request);
    }
}
