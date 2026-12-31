package com.example.userservice.service;

import com.example.userservice.model.User;
import com.example.userservice.repository.NotificationRepository;
import com.example.userservice.repository.UserRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository users;
    private final NotificationRepository notifications;

    public UserService(UserRepository users, NotificationRepository notifications) {
        this.users = users;
        this.notifications = notifications;
    }

    @Transactional
    public User register(String name, String email) {
        String normalizedEmail = email.strip().toLowerCase(Locale.ROOT);
        User user;
        try {
            user = users.insert(name.strip(), normalizedEmail);
        } catch (DuplicateKeyException e) {
            throw new EmailTakenException(normalizedEmail);
        }
        notifications.insert(user.id(), "Welcome, " + user.name() + "!");
        return user;
    }

    public List<User> findAll() {
        return users.findAll();
    }
}
