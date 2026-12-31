package com.example.userservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.userservice.broken.BrokenSignupService;
import com.example.userservice.repository.UserRepository;
import com.example.userservice.service.UserImportService;
import com.example.userservice.service.UserImportService.Row;
import com.example.userservice.service.UserService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;

@SpringBootTest
class TransactionTest {

    /** Fits users.name, but "Welcome, ...!" does not fit notifications.message, so the second insert fails. */
    static final String LONG_NAME = "x".repeat(80);

    @Autowired BrokenSignupService broken;
    @Autowired UserService userService;
    @Autowired UserImportService importService;
    @Autowired UserRepository users;

    @Test
    void serviceAloneLeavesHalfARegistration() {
        assertThatThrownBy(() -> broken.registerWithoutTransaction(LONG_NAME, "half@example.com"))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(users.existsByEmail("half@example.com")).isTrue();
    }

    @Test
    void transactionalRollsBackBothInserts() {
        assertThatThrownBy(() -> userService.register(LONG_NAME, "clean@example.com"))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(users.existsByEmail("clean@example.com")).isFalse();
    }

    @Test
    void callingYourOwnTransactionalMethodDoesNotRollBack() {
        assertThatThrownBy(() -> broken.registerAll(LONG_NAME, List.of("self@example.com")))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(users.existsByEmail("self@example.com")).isTrue();
    }

    @Test
    void callingAnotherServiceRollsBackOnlyTheBadRow() {
        List<String> failed = importService.importAll(List.of(
                new Row("Ana", "good@example.com"),
                new Row(LONG_NAME, "bad@example.com")));

        assertThat(failed).containsExactly("bad@example.com");
        assertThat(users.existsByEmail("good@example.com")).isTrue();
        assertThat(users.existsByEmail("bad@example.com")).isFalse();
    }
}
