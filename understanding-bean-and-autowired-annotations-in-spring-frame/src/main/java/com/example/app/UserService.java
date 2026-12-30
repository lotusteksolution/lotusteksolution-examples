package com.example.app;

import com.example.userlib.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    // One constructor, so Spring uses it without @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public String getUserInfo() {
        return "Live users: " + userRepository.findAll();
    }
}
