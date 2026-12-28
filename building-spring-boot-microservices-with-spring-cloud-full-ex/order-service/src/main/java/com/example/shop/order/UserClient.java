package com.example.shop.order;

import java.util.List;

import org.springframework.web.service.annotation.GetExchange;

public interface UserClient {

    record User(long id, String name) {}

    @GetExchange("/users")
    List<User> getUsers();
}
