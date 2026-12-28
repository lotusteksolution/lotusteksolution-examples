package com.example.shop.order;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

@Component
public class UserDirectory {

    private final UserClient userClient;

    public UserDirectory(UserClient userClient) {
        this.userClient = userClient;
    }

    public Map<Long, String> namesById() {
        return userClient.getUsers().stream()
                .collect(Collectors.toMap(UserClient.User::id, UserClient.User::name));
    }
}
