package com.example.userservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.example.userservice.model.User;
import com.example.userservice.repository.NotificationRepository;
import com.example.userservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;

class UserServiceTest {

    private final UserRepository users = mock();
    private final NotificationRepository notifications = mock();
    private final UserService service = new UserService(users, notifications);

    @Test
    void cleansTheEmailAndSendsAWelcome() {
        given(users.insert("Ana", "ana@example.com")).willReturn(new User(1, "Ana", "ana@example.com"));

        User user = service.register(" Ana ", " Ana@Example.com ");

        assertThat(user.email()).isEqualTo("ana@example.com");
        verify(notifications).insert(1, "Welcome, Ana!");
    }

    @Test
    void refusesATakenEmail() {
        given(users.insert("Ana", "ana@example.com")).willThrow(new DuplicateKeyException("email"));

        assertThatThrownBy(() -> service.register("Ana", "ana@example.com"))
                .isInstanceOf(EmailTakenException.class);
        verifyNoInteractions(notifications);
    }
}
