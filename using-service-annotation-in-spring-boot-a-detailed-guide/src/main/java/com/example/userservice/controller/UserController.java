package com.example.userservice.controller;

import com.example.userservice.model.User;
import com.example.userservice.service.EmailTakenException;
import com.example.userservice.service.UserNotFoundException;
import com.example.userservice.service.UserService;
import com.example.userservice.service.WelcomeService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    public record NewUser(@NotBlank @Size(max = 50) String name,
                          @NotBlank @Email @Size(max = 255) String email) {
    }

    private final UserService userService;
    private final WelcomeService welcomeService;

    public UserController(UserService userService, WelcomeService welcomeService) {
        this.userService = userService;
        this.welcomeService = welcomeService;
    }

    @GetMapping
    public List<User> all() {
        return userService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User register(@Valid @RequestBody NewUser body) {
        return userService.register(body.name(), body.email());
    }

    @GetMapping("/{id}/welcome")
    public String welcome(@PathVariable long id) {
        return welcomeService.welcome(id);
    }

    @ExceptionHandler
    ProblemDetail emailTaken(EmailTakenException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler
    ProblemDetail notFound(UserNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }
}
