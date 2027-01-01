package com.example.broken;

import java.util.Map;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.notify.Channel;

/** The version found in many tutorials. It starts fine and fails on the first request. */
@SpringBootApplication
public class BrokenApp {

    interface Notification {
        String send(String message);
    }

    @Service("emailNotification") // the name Spring gives a top-level EmailNotification class
    static class EmailNotification implements Notification {
        @Override
        public String send(String message) {
            return "Sending Email: " + message;
        }
    }

    @Component
    static class NotificationFactory {

        private final Map<String, Notification> notificationMap;

        NotificationFactory(Map<String, Notification> notificationMap) {
            this.notificationMap = notificationMap;
        }

        Notification getNotification(String type) {
            Notification notification = notificationMap.get(type.toLowerCase());
            if (notification == null) {
                throw new IllegalArgumentException("Unknown notification type: " + type);
            }
            return notification;
        }
    }

    @RestController
    static class BrokenController {

        private final NotificationFactory factory;

        BrokenController(NotificationFactory factory) {
            this.factory = factory;
        }

        @PostMapping("/notify/{type}")
        String send(@PathVariable String type, @RequestBody String message) {
            return factory.getNotification(type).send(message);
        }

        @PostMapping("/echo")
        String echo(@RequestBody String message) {
            return message;
        }

        @PostMapping("/typed/{channel}")
        String typed(@PathVariable Channel channel) {
            return channel.name();
        }
    }
}
