package com.example.users;

/** What clients get back: no password field. */
public record UserResponse(String username, String email, int age, String role) {

    static UserResponse from(UserRequest request) {
        return new UserResponse(request.username(), request.email(), request.age(), request.role());
    }
}
