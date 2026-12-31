package com.lotusteksolution.users;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private final Map<String, UserResponse> users = new ConcurrentHashMap<>(Map.of(
            "ana@example.com", new UserResponse("Ana", "ana@example.com", 500),
            "ben@example.com", new UserResponse("Ben", "ben@example.com", 900)));

    @PreAuthorize("hasRole('ADMIN') or (hasRole('SUPPORT') and #request.creditLimit() <= 1000)")
    public UserResponse createUser(UserRequest request) {
        return save(new UserResponse(request.name(), request.email(), request.creditLimit()));
    }

    @PreAuthorize("hasRole('ADMIN') or #email == authentication.name")
    public UserResponse getUser(String email) {
        UserResponse user = users.get(email);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        return user;
    }

    @Secured("ROLE_ADMIN")
    public void deleteUser(String email) {
        users.remove(email);
    }

    /** Public on purpose: the credit limit is decided here, not by the caller. */
    public UserResponse signUp(SignupRequest request) {
        return save(new UserResponse(request.name(), request.email(), 0));
    }

    private UserResponse save(UserResponse user) {
        if (users.putIfAbsent(user.email(), user) != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }
        return user;
    }
}
