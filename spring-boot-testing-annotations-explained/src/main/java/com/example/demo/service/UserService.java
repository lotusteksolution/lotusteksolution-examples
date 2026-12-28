package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final WelcomeEmailSender emailSender;

    public UserService(UserRepository userRepository, WelcomeEmailSender emailSender) {
        this.userRepository = userRepository;
        this.emailSender = emailSender;
    }

    public User createUser(String name) {
        User saved = userRepository.save(new User(null, name.strip()));
        emailSender.sendTo(saved.getName());
        return saved;
    }

    public User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }
}
