package com.example.users;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users") // no class-level @Validated
public class UserController {

    private final Map<String, UserResponse> users = new ConcurrentHashMap<>();

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody UserRequest request) {
        return save(request);
    }

    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    public List<UserResponse> createAll(
            @RequestBody @NotEmpty(message = "Send at least one user")
            List<@NotNull(message = "User cannot be null") @Valid UserRequest> requests) {
        return requests.stream().map(this::save).toList();
    }

    @GetMapping("/{username}")
    public ResponseEntity<UserResponse> find(
            @PathVariable @Size(min = 3, max = 20, message = "Username must be 3 to 20 characters")
            String username) {
        return ResponseEntity.ofNullable(users.get(username));
    }

    private UserResponse save(UserRequest request) {
        UserResponse user = UserResponse.from(request);
        users.put(user.username(), user);
        return user;
    }
}
