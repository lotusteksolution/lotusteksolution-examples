package com.example.userservice.broken;

import com.example.userservice.model.User;
import com.example.userservice.repository.NotificationRepository;
import com.example.userservice.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BrokenSignupService {

    private final UserRepository users;
    private final NotificationRepository notifications;

    public BrokenSignupService(UserRepository users, NotificationRepository notifications) {
        this.users = users;
        this.notifications = notifications;
    }

    // BUG: @Service alone starts no transaction
    public void registerWithoutTransaction(String name, String email) {
        User user = users.insert(name, email);
        notifications.insert(user.id(), "Welcome, " + name + "!");
    }

    @Transactional
    public void register(String name, String email) {
        User user = users.insert(name, email);
        notifications.insert(user.id(), "Welcome, " + name + "!");
    }

    // BUG: this.register() skips the proxy, so @Transactional is ignored
    public void registerAll(String name, List<String> emails) {
        for (String email : emails) {
            register(name, email);
        }
    }

    // BUG: the proxy cannot override a final method
    public final int countUsers() {
        return users.findAll().size();
    }
}
