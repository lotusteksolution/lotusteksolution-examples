package com.example.shop.order;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UserClientFallback {

    private static final Logger log = LoggerFactory.getLogger(UserClientFallback.class);

    public List<UserClient.User> getUsers(Throwable cause) {
        log.warn("user-service unavailable, returning no users: {}", cause.toString());
        return List.of();
    }
}
