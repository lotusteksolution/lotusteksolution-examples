package com.example.userservice.broken;

import com.example.userservice.model.User;
import com.example.userservice.repository.NotificationRepository;
import com.example.userservice.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class LeakyWelcomeService {

    private final UserRepository users;
    private final NotificationRepository notifications;

    private User currentUser; // BUG: one field, shared by every request

    public LeakyWelcomeService(UserRepository users, NotificationRepository notifications) {
        this.users = users;
        this.notifications = notifications;
    }

    public String welcome(long userId) {
        currentUser = users.findById(userId).orElseThrow();
        int unread = notifications.countFor(userId);
        return "Hi " + currentUser.name() + ", unread messages: " + unread;
    }
}
