package com.example.userservice.service;

import com.example.userservice.model.User;
import com.example.userservice.repository.NotificationRepository;
import com.example.userservice.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class WelcomeService {

    private final UserRepository users;
    private final NotificationRepository notifications;

    public WelcomeService(UserRepository users, NotificationRepository notifications) {
        this.users = users;
        this.notifications = notifications;
    }

    public String welcome(long userId) {
        User user = users.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        int unread = notifications.countFor(userId);
        return "Hi " + user.name() + ", unread messages: " + unread;
    }
}
