package com.example.users;

import com.example.logging.Masked;

public record NewUser(String name, String email, @Masked String password) {
}
