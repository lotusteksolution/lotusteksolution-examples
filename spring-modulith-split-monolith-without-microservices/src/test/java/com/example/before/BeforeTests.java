package com.example.before;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import com.example.before.notification.EmailSender;
import com.example.before.order.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.core.Violations;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class BeforeTests {

    @Autowired OrderService orders;
    @Autowired JdbcClient jdbc;
    @MockitoBean EmailSender email;

    @Test
    void theTangledShopBreaksTheModuleRules() {
        Violations violations = ApplicationModules.of(BeforeApplication.class).detectViolations();

        violations.getMessages().forEach(System.out::println);
        assertThat(violations.getMessages())
                .anyMatch(message -> message.contains("Cycle detected"))
                .anyMatch(message -> message.contains("depends on non-exposed type"));
    }

    @Test
    void aBrokenMailServerLosesTheOrder() {
        doThrow(new IllegalStateException("Mail server is down")).when(email).send(any(), any());

        assertThatThrownBy(() -> orders.place("KEYBOARD", 1, "ann@example.com"))
                .hasMessage("Mail server is down");

        assertThat(jdbc.sql("select count(*) from orders").query(Integer.class).single()).isZero();
    }
}
