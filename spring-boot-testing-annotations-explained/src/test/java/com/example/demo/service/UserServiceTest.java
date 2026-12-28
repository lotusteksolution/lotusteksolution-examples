package com.example.demo.service;

import java.util.Optional;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private WelcomeEmailSender emailSender;

    @InjectMocks
    private UserService userService;

    @Test
    void trimsTheNameAndSendsTheWelcomeEmail() {
        when(userRepository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        User user = userService.createUser("  Alice ");

        assertThat(user.getName()).isEqualTo("Alice");
        verify(emailSender).sendTo("Alice");
    }

    @Test
    void throwsWhenTheUserDoesNotExist() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUser(99L))
                .isInstanceOf(UserNotFoundException.class);
    }
}
