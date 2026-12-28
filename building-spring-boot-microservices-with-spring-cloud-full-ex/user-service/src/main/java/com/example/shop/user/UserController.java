package com.example.shop.user;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    record User(long id, String name) {}

    @GetMapping
    public List<User> getAllUsers() {
        return List.of(new User(1, "Alice"), new User(2, "Bob"), new User(3, "Charlie"));
    }
}
